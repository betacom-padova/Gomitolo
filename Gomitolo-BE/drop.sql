
    set client_min_messages = WARNING;

    alter table if exists cart 
       drop constraint if exists FKk0lcwd6e5q8ldue7je6efhdot;

    alter table if exists order 
       drop constraint if exists FKddb5m8ngt9gw2s99enl8odi20;

    alter table if exists product 
       drop constraint if exists FK1cmyhjvpymmug7wnecqwfy31w;

    drop table if exists cart cascade;

    drop table if exists order cascade;

    drop table if exists product cascade;

    drop table if exists product_type cascade;

    drop table if exists users cascade;
