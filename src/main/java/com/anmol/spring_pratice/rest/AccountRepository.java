package com.anmol.spring_pratice.rest;

import org.jspecify.annotations.NonNull;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;


@Repository
public interface AccountRepository extends JpaRepository<Account,Long> {
    //private final Map<Long,Account> store = new ConcurrentHashMap<>();
    //private final AtomicLong sequence = new AtomicLong();

    //public long nextId(){return sequence.incrementAndGet();}
    public Account save(@NonNull Account account);/*{
        store.put(account.getId(),account);
        return account;
    }*/
    public Optional<Account> findById(@NonNull Long id);/*{
        return Optional.ofNullable(store.get(id));
    }*/
    public List<Account> findAll();/*{
        //return new ArrayList<>(store.values());
    }*/
    public void deleteById(@NonNull Long id);/* {
        //return store.remove(id)!=null;
    }*/

}
