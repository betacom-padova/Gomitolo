
    set client_min_messages = WARNING;

    alter table if exists accessory 
       drop constraint if exists FKktey2wubn43e33twjj06kcx4n;

    alter table if exists cart 
       drop constraint if exists FKk0lcwd6e5q8ldue7je6efhdot;

    alter table if exists cart_item 
       drop constraint if exists FKs3p4c1u0wxi7wg88j5gxpxiqe;

    alter table if exists cart_item 
       drop constraint if exists FK248uajx6di85sc1oj4q17ksuo;

    alter table if exists food 
       drop constraint if exists FKb2j9dxl11a28tfqjf9qnm6w1t;

    alter table if exists order_item 
       drop constraint if exists FKfjo6lqrvdidibmpn9ptxok8o1;

    alter table if exists order_item 
       drop constraint if exists FKhpraxq28c9p8aljm2jebpun9s;

    alter table if exists orders 
       drop constraint if exists FKtb6jdc061vu6ydv1445lrigtb;

    alter table if exists product 
       drop constraint if exists FK1cmyhjvpymmug7wnecqwfy31w;

    drop table if exists accessory cascade;

    drop table if exists cart cascade;

    drop table if exists cart_item cascade;

    drop table if exists food cascade;

    drop table if exists order_item cascade;

    drop table if exists orders cascade;

    drop table if exists product cascade;

    drop table if exists product_type cascade;

    drop table if exists system_messages cascade;

    drop table if exists users cascade;
