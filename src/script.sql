create type invoice_status as enum ('DRAFT', 'CONFIRMED', 'PAID');
CREATE TABLE invoice (
                         id SERIAL PRIMARY KEY,
                         customer_name VARCHAR NOT NULL,
                         status invoice_status);
CREATE TABLE invoice_line (
                              id SERIAL PRIMARY KEY,
                              invoice_id INT NOT NULL REFERENCES invoice(id),
                              label VARCHAR NOT NULL,
                              quantity INT NOT NULL,
                              unit_price NUMERIC(10,2) NOT NULL
);

INSERT INTO invoice (id, customer_name, status) VALUES
                                                    (default, 'Alice', 'CONFIRMED'),
                                                    (default, 'Bob', 'PAID'),
                                                    (default, 'Charlie', 'DRAFT');

INSERT INTO invoice_line (invoice_id, label, quantity, unit_price) VALUES
                                                                       (1, 'Produit A', 2, 100),
                                                                       (1, 'Produit B', 1, 50),
                                                                       (2, 'Produit A', 5, 100),
                                                                       (2, 'Service C', 1, 200),
                                                                       (3, 'Produit B', 3, 50);

---1
SELECT i.id, i.customer_name, sum (il.quantity * il.unit_price) as totalInvoice
from invoice_line il
         join invoice i on il.invoice_id = i.id
group by i.id, i.customer_name
order by i.id;

---2
select i.customer_name, sum (il.quantity * il.unit_price) as totalInvoiceConfirmedOrPaid
from invoice_line il
         join invoice i on il.invoice_id = i.id
where i.status = 'CONFIRMED' or i.status = 'PAID'
group by i.customer_name;

---3
select sum( il.quantity *)
---4
select i.status,
       sum (
               case
                   when i.status = 'PAID' then (il.quantity * il.unit_price)
                   when i.status = 'CONFIRMED' then (il.quantity * il.unit_price)/2
                   else 0
                   end
       ) as computeWeightTurnover
from invoice_line il
         join invoice i on i.id = il.invoice_id
group by i.status;

CREATE TABLE tax_config (
                            id SERIAL PRIMARY KEY,
                            label VARCHAR NOT NULL,
                            rate NUMERIC(5,2) NOT NULL
);

INSERT INTO tax_config (label, rate) VALUES
    ('TVA STANDARD', 20);

---4
select i.customer_name,
       sum( il.quantity * il.unit_price) as total_HT,
       sum( ((il.quantity*il.unit_price) * tc.rate) / 100) as TVA,
       sum( ( il.quantity * il.unit_price) + ( ((il.quantity*il.unit_price) * tc.rate) / 100) ) as TTC
from invoice_line il
         join invoice i on il.invoice_id = i.id
         join tax_config tc on 1 = 1
group by i.customer_name;

---5
select i.status,
       sum(
               case
                   when i.status = 'PAID' then ((il.quantity * il.unit_price) +( ((il.quantity*il.unit_price) * tc.rate) / 100))
                   when i.status = 'CONFIRMED' then ((il.quantity * il.unit_price) + ( ((il.quantity*il.unit_price) * tc.rate) / 100))/2
                   else 0
                   end
       ) as CWTTTC
from invoice_line il
         join invoice i on i.id = il.invoice_id
         join tax_config tc on 1 = 1
group by i.status;