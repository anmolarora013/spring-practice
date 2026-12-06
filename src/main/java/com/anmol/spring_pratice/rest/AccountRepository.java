package com.anmol.spring_pratice.rest;

import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;


@Repository
public class AccountRepository {
    private final Map<Long,Account> store = new ConcurrentHashMap<>();
    private final AtomicLong sequence = new AtomicLong();

    public long nextId(){return sequence.incrementAndGet();}
    public Account save(Account account){
        store.put(account.getId(),account);
        return account;
    }
    public Optional<Account> findById(Long id){
        return Optional.ofNullable(store.get(id));
    }
    public List<Account> findAll(){
        return new ArrayList<>(store.values());
    }
    public boolean deleteById(Long id) {
        return store.remove(id)!=null;
    }

}
