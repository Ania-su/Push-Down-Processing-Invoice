package org.example;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

@AllArgsConstructor
@NoArgsConstructor
@Data
@ToString

public class InvoiceStatusTotals {
    private int id;
    private Double totalPaid;
    private Double totalConfirmed;
    private Double totalDraft;
}
