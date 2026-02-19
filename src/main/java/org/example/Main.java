package org.example;

import java.sql.SQLException;
import java.util.List;

public class Main {
    public static void main(String[] args) throws SQLException {
        DBConnection dbConnection = new DBConnection();
        DataRetriever dataRetriever = new DataRetriever(dbConnection);

        System.out.println("Total par facture : ");
        List<InvoiceTotal> it = dataRetriever.findInvoiceTotals();
        for (InvoiceTotal invoiceTotal : it) {
            System.out.println(invoiceTotal);
        }

        System.out.println("\nTotal des factures confirmés et payés: ");
        List<InvoiceTotal> itconfandpaid = dataRetriever.findConfirmedAndPaidInvoiceTotals();
        for (InvoiceTotal invoiceTotal : itconfandpaid) {
            System.out.println(invoiceTotal);
        }

        System.out.println("\nTotaux cumulés par statut : ");
        System.out.println(dataRetriever.computeStatusTotal());

        System.out.println("\nChiffre d'affaires pondérés : ");
        System.out.println(dataRetriever.findConfirmedAndPaidInvoiceTotals());

        System.out.println("\nAjout de la TVA : ");
        System.out.println(dataRetriever.computeWeightedTurnover());

        System.out.println("\nTotaux HT, TVA et TTC par facture : ");
        System.out.println(dataRetriever.findInvoiceTaxSummaries());

        System.out.println("\nChiffre d’affaires TTC pondéré : ");
        System.out.println(dataRetriever.computeWeightedTurnoverTTC());
    }
}