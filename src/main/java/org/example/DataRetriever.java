package org.example;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class DataRetriever {
    private final DBConnection dbconnection;

    public DataRetriever(DBConnection dbconnection) {
        this.dbconnection = dbconnection;
    }

    public List<InvoiceTotal> findInvoiceTotals() throws SQLException {
        List<InvoiceTotal> invoiceTotals = new ArrayList<>();

        String sql = """
                SELECT i.id, i.customer_name, i.status, sum (il.quantity * il.unit_price) as totalInvoice
                from invoice i
                         join invoice_line il on i.id = il.invoice_id
                group by i.id, i.customer_name, i.status
                """;
        try (Connection connection = dbconnection.getConnection()) {
            PreparedStatement ps = connection.prepareStatement(sql);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                InvoiceTotal invoiceTotal = new InvoiceTotal();
                invoiceTotal.setId(rs.getInt("id"));
                invoiceTotal.setCustomer_name(rs.getString("customer_name"));
                invoiceTotal.setStatus(InvoiceTotal.Status.valueOf(rs.getString("status")));
                invoiceTotal.setAmount(rs.getDouble("totalInvoice"));
                invoiceTotals.add(invoiceTotal);
            }
            return invoiceTotals;
        } catch (SQLException e) {
            throw new SQLException(e);
        }
    }

    public List<InvoiceTotal> findConfirmedAndPaidInvoiceTotals() {

        List<InvoiceTotal> invoiceTotals = new ArrayList<>();
        String sql = """
                    
                select i.id, i.customer_name, i.status, sum (il.quantity * il.unit_price) as totalInvoiceConfirmedOrPaid
                    from invoice i
                             join invoice_line il on i.id = il.invoice_id
                    where i.status = 'CONFIRMED' or i.status = 'PAID'
                    group by i.id, i.status, i.customer_name;
                    """;

        try (Connection connection = dbconnection.getConnection()){
            PreparedStatement  ps = connection.prepareStatement(sql);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                InvoiceTotal invoiceTotal = new InvoiceTotal();
                invoiceTotal.setId(rs.getInt("id"));
                invoiceTotal.setCustomer_name(rs.getString("customer_name"));
                invoiceTotal.setStatus(InvoiceTotal.Status.valueOf(rs.getString("status")));
                invoiceTotal.setAmount(rs.getDouble("totalInvoiceConfirmedOrPaid"));
                invoiceTotals.add(invoiceTotal);
            }
            return invoiceTotals;

        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    public InvoiceStatusTotals computeStatusTotal() {
                String sql = """
                select i.status, sum( il.quantity * il.unit_price) as statusTotal
                from invoice i
                join invoice_line il on
                i.id = il.invoice_id
                          group by i.status;
        """;
        InvoiceStatusTotals invoiceStatusTotal = new InvoiceStatusTotals();
        try (Connection connection = dbconnection.getConnection();
             PreparedStatement ps = connection.prepareStatement(sql);
             ResultSet rs = ps.executeQuery();
        ) {
            while (rs.next()) {
                if(rs.getString("status").equals("CONFIRMED")){
                    invoiceStatusTotal.setTotalConfirmed(rs.getDouble("statusTotal"));
                }
                if(rs.getString("status").equals("PAID")){
                    invoiceStatusTotal.setTotalPaid(rs.getDouble("statusTotal"));
                }
                else if(rs.getString("status").equals("DRAFT")){
                    invoiceStatusTotal.setTotalDraft(rs.getDouble("statusTotal"));
                }
            }

        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
        return invoiceStatusTotal;
    }

    public Double computeWeightedTurnover() {
        String sql = """
                select sum (
                            case
                                when i.status = 'PAID' then (il.quantity * il.unit_price)
                                when i.status = 'CONFIRMED' then (il.quantity * il.unit_price)/2
                                else 0
                            end
                       ) as computeWeightTurnover
                from invoice_line il
                join invoice i on i.id = il.invoice_id;
                """;

        double computeWeightTurnover = 0.0;
        try(Connection connection =
             dbconnection.getConnection();
            PreparedStatement ps = connection.prepareStatement(sql);
        ){
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                computeWeightTurnover = rs.getDouble("computeWeightTurnover");
            }
        }
        catch (SQLException e) {
            throw new RuntimeException(e);
        }
        return computeWeightTurnover;
    }

    public List<InvoiceTaxSummary> findInvoiceTaxSummaries() {
        List<InvoiceTaxSummary> invoiceTaxSummaries = new ArrayList<>();
        String sql = """
                select i.id, i.customer_name,
                       sum( il.quantity * il.unit_price) as total_HT,
                       sum( ((il.quantity*il.unit_price) * tc.rate) / 100) as TVA,
                       sum( ( il.quantity * il.unit_price) + ( ((il.quantity*il.unit_price) * tc.rate) / 100) ) as TTC
                from invoice_line il
                join invoice i on il.invoice_id = i.id
                join tax_config tc on 1 = 1
                group by i.id, i.customer_name;
                """;

        try( Connection connection = dbconnection.getConnection();
             PreparedStatement ps = connection.prepareStatement(sql);
        ) {
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                InvoiceTaxSummary ivt = new InvoiceTaxSummary();
                ivt.setId(rs.getInt("id"));
                ivt.setHT(rs.getInt("total_HT"));
                ivt.setTVA(rs.getInt("TVA"));
                ivt.setTTC(rs.getInt("TTC"));
                invoiceTaxSummaries.add(ivt);
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
        return invoiceTaxSummaries;
    }

    public BigDecimal computeWeightedTurnoverTTC() {
        String sql = """
                select
                       sum(
                            case
                                when i.status = 'PAID' then ((il.quantity * il.unit_price) +( ((il.quantity*il.unit_price) * tc.rate) / 100))
                                when i.status = 'CONFIRMED' then ((il.quantity * il.unit_price) + ( ((il.quantity*il.unit_price) * tc.rate) / 100))/2
                                else 0
                            end
                       ) as CWTTTC
                from invoice_line il
                join invoice i on i.id = il.invoice_id
                join tax_config tc on 1 = 1;
                """;
        BigDecimal CWTTTC = new BigDecimal(0);
        try(Connection connection = dbconnection.getConnection();
            PreparedStatement ps = connection.prepareStatement(sql);
            ResultSet rs = ps.executeQuery();
        ) {
            while (rs.next()) {
                CWTTTC = rs.getBigDecimal("CWTTTC");
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
        return CWTTTC;
    }
}