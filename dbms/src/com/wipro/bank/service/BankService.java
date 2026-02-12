package com.wipro.bank.service;

import com.wipro.bank.bean.TransferBean;
import com.wipro.bank.dao.BankDAO;
import com.wipro.bank.util.InsufficientFundException;

public class BankService {

    BankDAO bankDAO = new BankDAO();

    public String checkBalance(String accountNumber) {
        if (!bankDAO.validateAccount(accountNumber)) return "ACCOUNT NUMBER INVALID";
        float balance = bankDAO.findBalance(accountNumber);
        return "BALANCE: " + balance;
    }

    public String transfer(TransferBean transferBean) throws InsufficientFundException {
        if (transferBean == null) return "INVALID";

        String fromACC = transferBean.getFromAccountNumber();
        String toACC = transferBean.getToAccountNumber();

        if (!bankDAO.validateAccount(fromACC) || !bankDAO.validateAccount(toACC)) return "INVALID ACCOUNT";

        float fromBalance = bankDAO.findBalance(fromACC);
        float amount = transferBean.getAmount();

      //  if (fromBalance < amount) throw new InsufficientFundException("INSUFFICIENT FUNDS");

        boolean success = bankDAO.transferAmount(transferBean);
        return success ? "SUCCESS" : "FAILURE";
    }
}
