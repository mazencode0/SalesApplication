package com.ghostev.salesapp.Data

import android.content.ContentValues
import android.content.Context
import android.database.Cursor
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import android.util.Log
import android.widget.Toast
import androidx.constraintlayout.widget.ConstraintSet
import androidx.core.graphics.createBitmap
import com.ghostev.salesapp.Utils.Client
import com.ghostev.salesapp.Utils.Constants
import com.ghostev.salesapp.Utils.Product
import com.ghostev.salesapp.Utils.Transaction
import kotlin.coroutines.Continuation

class DBHelper(private val context: Context) : SQLiteOpenHelper(
    context, Constants.DATABASE_NAME, null,
    Constants.DATABASE_VERSION
) {
    override fun onCreate(db: SQLiteDatabase) {
        val CreateProductsTable = """
            CREATE TABLE ${Constants.TABLE_PRODUCT} (
            ${Constants.TP_ID} INTEGER PRIMARY KEY AUTOINCREMENT,
            ${Constants.TP_NAME} TEXT NOT NULL,
            ${Constants.TP_COUNT} INTEGER,
            ${Constants.TP_PRICE} REAL,
            ${Constants.TP_TOTAL_PRICE} REAL
            );
        """.trimIndent()

        val CreateClientsTable = """
            CREATE TABLE ${Constants.TABLE_CLIENTS} (
            ${Constants.TC_ID} INTEGER PRIMARY KEY AUTOINCREMENT,
            ${Constants.TC_NAME} TEXT NOT NULL,
            ${Constants.TC_NOTES} TEXT,
            ${Constants.TC_PHONE} TEXT NOT NULL,
            ${Constants.TC_LATITUDE} TEXT,
            ${Constants.TC_LONGITUDE} TEXT,
            ${Constants.TC_REGISTER_DATE} TEXT,
            ${Constants.TC_BUY_TIMES} INTEGER,
            ${Constants.TC_MONEY_SPENT} REAL,
            ${Constants.TC_MY_PROFIT} REAL,
            ${Constants.TC_DEBT} REAL NOT NULL,
            ${Constants.TC_IS_ACTIVE} INTEGER
            );
        """.trimIndent()


        val CreateTransactionsTable = """
            CREATE TABLE ${Constants.TABLE_TRANSACTIONS} (
            ${Constants.TT_ID} INTEGER PRIMARY KEY AUTOINCREMENT,
            ${Constants.TT_DATE} TEXT ,
            ${Constants.TT_KIND} TEXT ,
            ${Constants.TT_NAME} TEXT  ,
            ${Constants.TT_CLIENT} TEXT,
            ${Constants.TT_COUNT} INTEGER  ,
            ${Constants.TT_REMAINING_COUNT} INTEGER  ,
            ${Constants.TT_UNIT_PRICE} REAL  ,
            ${Constants.TT_PROFIT} REAL,
            ${Constants.TT_TOTAL_MONEY} REAL  ,
            ${Constants.TT_REMAINING_MONEY} REAL); 
        """.trimIndent()

        val CreateBankTable = """
            CREATE TABLE ${Constants.TABLE_BANK} (
            ${Constants.TB_ID} INTEGER PRIMARY KEY AUTOINCREMENT,
            ${Constants.TB_MONEY} REAL
            );
        """.trimIndent()



        db.execSQL(CreateProductsTable)
        db.execSQL(CreateClientsTable)
        db.execSQL(CreateTransactionsTable)
        db.execSQL(CreateBankTable)

    }

    override fun onUpgrade(
        db: SQLiteDatabase,
        oldVersion: Int,
        newVersion: Int
    ) {
        //Constants.DATABASE_VERSION = 2

        //db.execSQL("DROP TABLE IF EXISTS ${Constants.TABLE_PRODUCT}")
        //db.execSQL("DROP TABLE IF EXISTS ${Constants.TABLE_CLIENTS}")
        //db.execSQL("DROP TABLE IF EXISTS ${Constants.TABLE_TRANSACTIONS}")
        //db.execSQL("DROP TABLE IF EXISTS ${Constants.TABLE_BANK}")

        if(oldVersion < 4){
            db.execSQL("""
                ALTER TABLE ${Constants.TABLE_TRANSACTIONS}
                ADD COLUMN ${Constants.TT_PROFIT} REAL DEFAULT 0
            """.trimIndent())
        }


        //onCreate(db)
    }

    fun ResetAllDatabase() {
        val db = this.writableDatabase

        db.beginTransaction()
        try {
            // Drop all tables
            db.execSQL("DROP TABLE IF EXISTS ${Constants.TABLE_CLIENTS}")
            db.execSQL("DROP TABLE IF EXISTS ${Constants.TABLE_PRODUCT}")
            db.execSQL("DROP TABLE IF EXISTS ${Constants.TABLE_TRANSACTIONS}")
            db.execSQL("DROP TABLE IF EXISTS ${Constants.TABLE_BANK}")

            // Re-create all tables
            onCreate(db)

            db.setTransactionSuccessful()
        } finally {
            db.endTransaction()
        }
    }

    fun InsertProduct(name: String) {
        val db = writableDatabase
        val values = ContentValues().apply {
            put(Constants.TP_NAME, name)
        }


        db.insert(Constants.TABLE_PRODUCT, null, values)
        db.close()
    }

    fun GetProductsNames(): MutableList<String> {
        var productList = mutableListOf<String>()

        val db = readableDatabase

        val query = "SELECT * FROM ${Constants.TABLE_PRODUCT} ORDER BY ${Constants.TP_ID} DESC"
        val cursor = db.rawQuery(query, null)

        if (cursor.moveToFirst()) {
            do {
                val name = cursor.getString(cursor.getColumnIndexOrThrow(Constants.TP_NAME))
                productList.add(name)
            } while (cursor.moveToNext())
        }

        cursor.close()
        db.close()

        return productList
    }

    fun GetTotalGoodsPrice(): String {
        var totalPrice: Double = 0.0

        val db = readableDatabase

        val query = "SELECT * FROM ${Constants.TABLE_PRODUCT}"
        val cursor = db.rawQuery(query, null)

        if (cursor.moveToFirst()) {
            do {
                val price = cursor.getDouble(cursor.getColumnIndexOrThrow(Constants.TP_TOTAL_PRICE))
                totalPrice += price
            } while (cursor.moveToNext())
        }

        cursor.close()
        db.close()

        return "%.2f".format(totalPrice)
    }

    fun GetCertainProduct(name: String): Product?{
        val db = readableDatabase

        val cursor = db.rawQuery(
            "SELECT * FROM ${Constants.TABLE_PRODUCT} WHERE ${Constants.TP_NAME} = ?",
            arrayOf(name)
        )

        if(!cursor.moveToFirst()){
            cursor.close()
            db.close()
            return null
        }

        var product: Product? = null

        val id = cursor.getLong(cursor.getColumnIndexOrThrow(Constants.TP_ID))
        val name = cursor.getString(cursor.getColumnIndexOrThrow(Constants.TP_NAME))
        val count = cursor.getInt(cursor.getColumnIndexOrThrow(Constants.TP_COUNT))
        val price = cursor.getDouble(cursor.getColumnIndexOrThrow(Constants.TP_PRICE))

        product = Product(id, name, count, price)

        cursor.close()
        db.close()

        return product
    }

    fun UpdateProduct(id: Int, count: Int, price: Double, totalPrice: Double) {
        val db = writableDatabase

         var values = ContentValues().apply {
            put(Constants.TP_COUNT, count)
            put(Constants.TP_PRICE, price)
            put(Constants.TP_TOTAL_PRICE, totalPrice)
        }

        db.update(Constants.TABLE_PRODUCT, values, "id = ?", arrayOf(id.toString()))

        db.close()
    }

    fun GetListOfProductsData(): MutableList<Product> {
        val db = readableDatabase

        var ProductsList: MutableList<Product> = mutableListOf()

        val query = "SELECT * FROM ${Constants.TABLE_PRODUCT}"
        val cursor = db.rawQuery(query, null)

        if (cursor.moveToFirst())
            do {
                var product: Product? = null

                val id = cursor.getLong(cursor.getColumnIndexOrThrow(Constants.TP_ID))
                val name = cursor.getString(cursor.getColumnIndexOrThrow(Constants.TP_NAME))
                val count = cursor.getInt(cursor.getColumnIndexOrThrow(Constants.TP_COUNT))
                val price = cursor.getDouble(cursor.getColumnIndexOrThrow(Constants.TP_PRICE))
                product = Product(id, name, count, price)

                ProductsList.add(product)
            } while (cursor.moveToNext())

        cursor.close()
        db.close()

        return ProductsList

    }

    fun DeleteWholeProduct(name: String) {
        val db = writableDatabase
        db.delete(Constants.TABLE_PRODUCT, "${Constants.TP_NAME}=?", arrayOf(name))
        db.close()
    }

    fun InsertTransaction(transaction: Transaction) {
        val db = writableDatabase

        val values = ContentValues().apply {
            put(Constants.TT_DATE, transaction.date)
            put(Constants.TT_KIND, transaction.kind)
            put(Constants.TT_NAME, transaction.name)
            put(Constants.TT_CLIENT, transaction.client)
            put(Constants.TT_COUNT, transaction.count)
            put(Constants.TT_REMAINING_COUNT, transaction.remainingCount)
            put(Constants.TT_UNIT_PRICE, transaction.unitPrice)
            put(Constants.TT_PROFIT, transaction.profit)
            put(Constants.TT_TOTAL_MONEY, transaction.totalMoney)
            put(Constants.TT_REMAINING_MONEY, transaction.remainingMoney)
        }

        db.insert(Constants.TABLE_TRANSACTIONS, null, values)

        db.close()
    }

    fun GetAllTransactions(): MutableList<Transaction> {
        val db = readableDatabase
        val TransactionsList: MutableList<Transaction> = mutableListOf()

        val query = "SELECT * FROM ${Constants.TABLE_TRANSACTIONS}"
        val cursor = db.rawQuery(query, null)

        if (cursor.moveToFirst()) {
            do {
                var transaction: Transaction;

                val id = cursor.getInt(cursor.getColumnIndexOrThrow(Constants.TT_ID))
                val date = cursor.getString(cursor.getColumnIndexOrThrow(Constants.TT_DATE))
                val kind = cursor.getString(cursor.getColumnIndexOrThrow(Constants.TT_KIND))
                val name = cursor.getString(cursor.getColumnIndexOrThrow(Constants.TT_NAME))
                val client = cursor.getString(cursor.getColumnIndexOrThrow(Constants.TT_CLIENT))
                val count = cursor.getInt(cursor.getColumnIndexOrThrow(Constants.TT_COUNT))
                val remainingCount =
                    cursor.getInt(cursor.getColumnIndexOrThrow(Constants.TT_REMAINING_COUNT))
                val unitPrice =
                    cursor.getFloat(cursor.getColumnIndexOrThrow(Constants.TT_UNIT_PRICE))
                val profit =
                    cursor.getFloat(cursor.getColumnIndexOrThrow(Constants.TT_PROFIT))
                val totalMoney =
                    cursor.getFloat(cursor.getColumnIndexOrThrow(Constants.TT_TOTAL_MONEY))
                val remainingMoney =
                    cursor.getFloat(cursor.getColumnIndexOrThrow(Constants.TT_REMAINING_MONEY))

                transaction = Transaction(
                    id,
                    date,
                    kind,
                    name,
                    client,
                    count,
                    remainingCount,
                    unitPrice,
                    profit,
                    totalMoney,
                    remainingMoney
                )

                TransactionsList.add(transaction)

            } while (cursor.moveToNext())
        }

        cursor.close()
        db.close()

        return TransactionsList
    }

    fun DeleteTransaction(id: Int) {
        val db = writableDatabase
        db.delete(Constants.TABLE_TRANSACTIONS, "${Constants.TT_ID}=?", arrayOf(id.toString()))
        db.close()
    }

    fun InsertNewClient(client: Client) {
        val db = writableDatabase
        val values = ContentValues().apply {
            put(Constants.TC_NAME, client.name)
            put(Constants.TC_PHONE, client.phone)
            put(Constants.TC_NOTES, client.notes)
            put(Constants.TC_LATITUDE, client.latitude)
            put(Constants.TC_LONGITUDE, client.longitude)
            put(Constants.TC_REGISTER_DATE, client.registeration_date)
            put(Constants.TC_BUY_TIMES, client.buy_times)
            put(Constants.TC_MONEY_SPENT, client.money_spent)
            put(Constants.TC_MY_PROFIT, client.my_profit)
            put(Constants.TC_DEBT, client.debt)
            put(Constants.TC_IS_ACTIVE, client.is_active)
        }

        db.insert(Constants.TABLE_CLIENTS, null, values)
        db.close()
    }

    fun GetAllClients(): List<Client> {
        val clients = mutableListOf<Client>()
        val db = this.readableDatabase
        val cursor =
            db.rawQuery("SELECT * FROM ${Constants.TABLE_CLIENTS}", null) // Replace "Clients" with your table name

        if (cursor.moveToFirst()) {
            do {
                val id = cursor.getInt(cursor.getColumnIndexOrThrow(Constants.TC_ID))
                val name = cursor.getString(cursor.getColumnIndexOrThrow(Constants.TC_NAME))
                val phone = cursor.getString(cursor.getColumnIndexOrThrow(Constants.TC_PHONE))
                val notes = cursor.getString(cursor.getColumnIndexOrThrow(Constants.TC_NOTES))
                val latitude = cursor.getString(cursor.getColumnIndexOrThrow(Constants.TC_LATITUDE))
                val longitude = cursor.getString(cursor.getColumnIndexOrThrow(Constants.TC_LONGITUDE))
                val registerDate = cursor.getString(cursor.getColumnIndexOrThrow(Constants.TC_REGISTER_DATE))
                val buyTimes = cursor.getInt(cursor.getColumnIndexOrThrow(Constants.TC_BUY_TIMES))
                val totalSpent = cursor.getFloat(cursor.getColumnIndexOrThrow(Constants.TC_MONEY_SPENT))
                val totalProfit = cursor.getFloat(cursor.getColumnIndexOrThrow(Constants.TC_MY_PROFIT))
                val debt = cursor.getFloat(cursor.getColumnIndexOrThrow(Constants.TC_DEBT))
                val isActive = cursor.getInt(cursor.getColumnIndexOrThrow(Constants.TC_IS_ACTIVE)) == 1

                val client = Client(
                    id,
                    name,
                    phone,
                    notes,
                    latitude,
                    longitude,
                    registerDate,
                    buyTimes,
                    totalSpent,
                    totalProfit,
                    debt,
                    isActive
                )

                clients.add(client)
            } while (cursor.moveToNext())
        }

        cursor.close()
        db.close()

        return clients
    }

    fun DeleteClient(id: Int){
        val db = writableDatabase
        db.delete(Constants.TABLE_CLIENTS, "${Constants.TC_ID}=?", arrayOf(id.toString()))

        db.close()
    }

    fun UpdateClient(client: Client) {
        val db = this.writableDatabase
        val contentValues = ContentValues()

        contentValues.put(Constants.TC_NAME, client.name)
        contentValues.put(Constants.TC_PHONE, client.phone)
        contentValues.put(Constants.TC_DEBT, client.debt)
        contentValues.put(Constants.TC_NOTES, client.notes)
        contentValues.put(Constants.TC_IS_ACTIVE, if (client.is_active) 1 else 0)
        contentValues.put(Constants.TC_LATITUDE, client.latitude)
        contentValues.put(Constants.TC_LONGITUDE, client.longitude)

        contentValues.put(Constants.TC_BUY_TIMES, client.buy_times)
        contentValues.put(Constants.TC_MONEY_SPENT, client.money_spent)
        contentValues.put(Constants.TC_MY_PROFIT, client.my_profit)

        val result = db.update(
            Constants.TABLE_CLIENTS,
            contentValues,
            "${Constants.TC_ID} = ?",
            arrayOf(client.id.toString())
        )

        db.close()
    }

    fun GetOneClient(name: String): Client?{
        val db = this.readableDatabase
        var client: Client? = null

        val cursor = db.rawQuery(
            "SELECT * FROM ${Constants.TABLE_CLIENTS} WHERE ${Constants.TC_NAME} = ?",
            arrayOf(name)
        )

        if (cursor.moveToFirst()) {
            val id = cursor.getInt(cursor.getColumnIndexOrThrow(Constants.TC_ID))
            val name = cursor.getString(cursor.getColumnIndexOrThrow(Constants.TC_NAME))
            val phone = cursor.getString(cursor.getColumnIndexOrThrow(Constants.TC_PHONE))
            val notes = cursor.getString(cursor.getColumnIndexOrThrow(Constants.TC_NOTES))
            val latitude = cursor.getString(cursor.getColumnIndexOrThrow(Constants.TC_LATITUDE))
            val longitude = cursor.getString(cursor.getColumnIndexOrThrow(Constants.TC_LONGITUDE))
            val registerDate = cursor.getString(cursor.getColumnIndexOrThrow(Constants.TC_REGISTER_DATE))
            val buyTimes = cursor.getInt(cursor.getColumnIndexOrThrow(Constants.TC_BUY_TIMES))
            val moneySpent = cursor.getFloat(cursor.getColumnIndexOrThrow(Constants.TC_MONEY_SPENT))
            val myProfit = cursor.getFloat(cursor.getColumnIndexOrThrow(Constants.TC_MY_PROFIT))
            val debt = cursor.getFloat(cursor.getColumnIndexOrThrow(Constants.TC_DEBT))
            val isActive = cursor.getInt(cursor.getColumnIndexOrThrow(Constants.TC_IS_ACTIVE)) == 1

            client = Client(
                id,
                name,
                phone,
                notes,
                latitude,
                longitude,
                registerDate,
                buyTimes,
                moneySpent,
                myProfit,
                debt,
                isActive
            )
        }

        cursor.close()
        db.close()

        return client
    }

    fun UpdateBank(money: Float){
        val db = writableDatabase
        val contentValues = ContentValues()

        contentValues.put(Constants.TB_MONEY, money)

        db.update(
            Constants.TABLE_BANK,
            contentValues,
            "${Constants.TB_ID} = 1",
            null
        )

        db.close()
    }

    fun ReadBank(): Float{
        val db = readableDatabase

        val cursor = db.rawQuery(
            "SELECT * FROM ${Constants.TABLE_BANK} WHERE ${Constants.TB_ID} = 1",
            null
        )

        if(!cursor.moveToFirst()){
            db.close()
            val DB = writableDatabase

            val values = ContentValues().apply {
                put(Constants.TB_MONEY, 0.toFloat())
            }

            DB.insert(Constants.TABLE_BANK, null, values)
            DB.close()

            return 0.toFloat()
        }

        var myMoney = cursor.getFloat(cursor.getColumnIndexOrThrow(Constants.TB_MONEY))

        cursor.close()
        db.close()

        return myMoney
    }
}