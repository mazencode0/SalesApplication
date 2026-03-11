package com.ghostev.salesapp.Utils

class Constants() {

    companion object {
         val DATABASE_NAME = "sales.db"
         const val DATABASE_VERSION = 4

        //Products table
         val TABLE_PRODUCT = "products_table"
         val TP_ID = "id"
         val TP_NAME = "name"
         val TP_COUNT = "count"
         val TP_PRICE = "price"
         val TP_TOTAL_PRICE = "totalprice"

        //Clients Table
        val TABLE_CLIENTS = "clients_table"
        val TC_ID = "id"
        val TC_NAME = "name"
        val TC_PHONE = "phone"
        val TC_LATITUDE = "latitude"
        val TC_LONGITUDE = "longitude"
        val TC_REGISTER_DATE = "register_date"
        val TC_BUY_TIMES = "total_buy_times"
        val TC_MONEY_SPENT = "total_money_spent"
        val TC_MY_PROFIT = "my_profit"
        val TC_NOTES = "notes"
        val TC_DEBT = "debt"
        val TC_IS_ACTIVE = "isactive"

        //Transactions Table
        val TABLE_TRANSACTIONS = "transactions_table"
        val TT_ID = "id"
        val TT_DATE = "date"
        val TT_KIND = "kind"
        val TT_NAME = "name"
        val TT_CLIENT = "client"
        val TT_COUNT = "count"
        val TT_REMAINING_COUNT = "remaining_count"
        val TT_UNIT_PRICE = "unit_price"
        val TT_PROFIT = "profit"
        val TT_TOTAL_MONEY = "total_money"
        val TT_REMAINING_MONEY = "remaining_money"

        //Bank Table
        val BANK_PREFS_ID = "bank_id"
        val BANK_PREFS_MONEY = "bank_money_id"

        val TABLE_BANK = "bank_table"
        val TB_ID = "id"
        val TB_MONEY = "money"
    }

}
