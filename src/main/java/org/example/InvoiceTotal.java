package org.example;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

@AllArgsConstructor
@NoArgsConstructor
@Data
@ToString

public class InvoiceTotal {
    public enum Status {
        PAID, CONFIRMED, DRAFT
    }
    private int id;
    private String customer_name;
    private Status status;
    private Double amount;
}
