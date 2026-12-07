
    set client_min_messages = WARNING;

    alter table if exists product 
       drop constraint if exists FK1cmyhjvpymmug7wnecqwfy31w;

    drop table if exists product cascade;

    drop table if exists product_type cascade;
