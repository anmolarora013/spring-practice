package com.anmol.spring_pratice.rest;

import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class AccountService {
    private final AccountRepository accountRepository;
    public AccountService(AccountRepository accountRepository){
        this.accountRepository = accountRepository;
    }

    public AccountResponse create(CreateAccountRequest request){
        Account account =new Account(accountRepository.nextId(),request.holderName(),request.balance(),AccountStatus.ACTIVE);

        return toResponse(accountRepository.save(account));
    }
    private Account findOrThrow(Long id){
        return accountRepository.findById(id).orElseThrow(()-> new AccountNotFoundException(id));
    }
    public AccountResponse get(Long id){
        Account account = findOrThrow(id);
        return toResponse(account);
    }
    public AccountResponse update(Long id,UpdateAccountRequest request){
        Account account = findOrThrow(id);
        account.setHolderName(request.holderName());
        account.setBalance(request.balance());

        return toResponse(accountRepository.save(account));
    }
    public List<AccountResponse> list(){
//        List<Account> accounts = accountRepository.findAll();
//        List<AccountResponse> accountsResponse = new ArrayList<>();
//
//        for(Account account:accounts){
//            accountsResponse.add(toResponse(account));
//        }
//        return accountsResponse;
        return accountRepository.findAll().stream().map(this::toResponse).toList();
    }
    public void delete(Long id){
        boolean deleted = accountRepository.deleteById(id);

        if (!deleted) throw new AccountNotFoundException(id);
    }

    private AccountResponse toResponse(Account account){
        return new AccountResponse(account.getId(),account.getHolderName(),account.getBalance(),account.getStatus());
    }
}
