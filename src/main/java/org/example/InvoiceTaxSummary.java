package org.example;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

@AllArgsConstructor
@NoArgsConstructor
@Data
@ToString

public class InvoiceTaxSummary {
    private int id;
    private int HT;
    private int TVA;
    private int TTC;
}
