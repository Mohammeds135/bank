package com.wipro.bank.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import com.wipro.bank.bean.TransferBean;
import com.wipro.bank.util.DButil;

public class BankDAO {

    public boolean validateAccount(String accountNumber) {
        String query = "SELECT 1 FROM ACCOUNT_TBL WHERE ACCOUNT_NUMBER = ?";
        try (Connection con = DButil.getDBConnection();
             PreparedStatement ps = con.prepareStatement(query)) {

            ps.setString(1, accountNumber);
            ResultSet rs = ps.executeQuery();
            return rs.next();

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public float findBalance(String accountNumber) {
        String query = "SELECT BALANCE FROM ACCOUNT_TBL WHERE ACCOUNT_NUMBER = ?";
        try (Connection con = DButil.getDBConnection();
             PreparedStatement ps = con.prepareStatement(query)) {

            ps.setString(1, accountNumber);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return rs.getFloat("BALANCE");

        } catch (SQLException e) {
            e.printStackTrace();
        }
        return -1;
    }

    public boolean transferAmount(TransferBean bean) {
        String debitSQL = "UPDATE ACCOUNT_TBL SET BALANCE = BALANCE - ? WHERE ACCOUNT_NUMBER = ?";
        String creditSQL = "UPDATE ACCOUNT_TBL SET BALANCE = BALANCE + ? WHERE ACCOUNT_NUMBER = ?";
        String insertTransferSQL = "INSERT INTO TRANSFER_TBL(Transaction_ID, Account_Number, Benificiary_Account_Number, Transaction_Date, Transaction_Amount) VALUES (transaction_seq.NEXTVAL, ?, ?, ?, ?)";

        try (Connection con = DButil.getDBConnection()) {
            con.setAutoCommit(false);

            PreparedStatement ps1 = con.prepareStatement(debitSQL);
            ps1.setFloat(1, bean.getAmount());
            ps1.setString(2, bean.getFromAccountNumber());
            ps1.executeUpdate();

            PreparedStatement ps2 = con.prepareStatement(creditSQL);
            ps2.setFloat(1, bean.getAmount());
            ps2.setString(2, bean.getToAccountNumber());
            ps2.executeUpdate();

          
            PreparedStatement ps3 = con.prepareStatement(insertTransferSQL);
            ps3.setString(1, bean.getFromAccountNumber());
            ps3.setString(2, bean.getToAccountNumber());
            ps3.setDate(3, new java.sql.Date(bean.getDateOfTransaction().getTime()));
            ps3.setFloat(4, bean.getAmount());
            ps3.executeUpdate();

            con.commit();
            return true;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
}
