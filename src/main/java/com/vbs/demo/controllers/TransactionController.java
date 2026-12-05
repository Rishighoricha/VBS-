package com.vbs.demo.controllers;

import com.vbs.demo.dto.TransactionDto;
import com.vbs.demo.dto.TransferDto;
import com.vbs.demo.models.Transactions;
import com.vbs.demo.models.User;
import com.vbs.demo.repositories.TranscationRepo;
import com.vbs.demo.repositories.UserRepo;
import jakarta.transaction.Transaction;
import lombok.Data;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@CrossOrigin(origins = "*")
public class TransactionController {
    @Autowired
    UserRepo userRepo;
    @Autowired
    TranscationRepo transcationRepo;
    @PostMapping("/deposit")
    public String deposit(@RequestBody TransactionDto obj)
    {
        User user= userRepo.findById(obj.getId()).orElseThrow(()->new RuntimeException("User not Found"));
        double newBalance = user.getBalance()+obj.getAmount();
        user.setBalance(newBalance);
        userRepo.save(user);

        Transactions t = new Transactions();
        t.setAmount(obj.getAmount());
        t.setCurrBalance(newBalance);
        t.setDescription("Rs "+obj.getAmount()+ "Desposited Succesfully");
        t.setUserId(obj.getId());
        transcationRepo.save(t);
        return "Deposit Successful";
    }

    @PostMapping("/withdraw")
    public String withdraw(@RequestBody TransactionDto obj)
    {
        User user= userRepo.findById(obj.getId())
                .orElseThrow(()->new RuntimeException("User not Found"));
        double newBalance = user.getBalance()-obj.getAmount();
        if(newBalance < 0) return "Insufficient Balance";
        user.setBalance(newBalance);
        userRepo.save(user);

        Transactions t = new Transactions();
        t.setAmount(obj.getAmount());
        t.setCurrBalance(newBalance);
        t.setDescription("Rs "+obj.getAmount()+ " WithDrawal Successfully");
        t.setUserId(obj.getId());
        transcationRepo.save(t);
        return "Withdrawal Successful";
    }

    @PostMapping("/transfer")
    public String transfer(@RequestBody TransferDto obj)
    {
        User sender = userRepo.findById(obj.getId()).orElseThrow(()->new RuntimeException("User not found"));
        User rec = userRepo.findByUsername(obj.getUsername());
        if(rec==null) return "Username not found";
        if(obj.getAmount()<1) return "Amount is invalid";
        if(sender.getId()== rec.getId()) return "Self Transfer Invalid";
        double sbalance=sender.getBalance()-obj.getAmount();

        if(sbalance<0) return "Insufficient Balance";

        sender.setBalance(sbalance);
        rec.setBalance(rec.getBalance()+obj.getAmount());

        userRepo.save(sender);
        userRepo.save(rec);

        Transactions t1 = new Transactions();
        Transactions t2 = new Transactions();

        t1.setAmount(obj.getAmount());
        t1.setCurrBalance(sbalance);
        t1.setDescription("Rs "+ obj.getAmount()+" send to "+ rec.getUsername());
        t1.setUserId(sender.getId());

        t2.setAmount(obj.getAmount());
        t2.setCurrBalance(sbalance);
        t2.setDescription("Rs "+ obj.getAmount()+" received from "+ sender.getUsername());
        t2.setUserId(sender.getId());

        transcationRepo.save(t1);
        transcationRepo.save(t2);

        return "Transfer completed Successfully";
    }

    @GetMapping("/passbook/{id}")
    public List<Transactions> getPassbook(@PathVariable int id)
    {
        return transcationRepo.findAllByUserId(id);
    }

}
