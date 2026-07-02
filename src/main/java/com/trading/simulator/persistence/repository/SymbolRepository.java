// Symbol Repository interface

package com.trading.simulator.persistence.repository;

import java.util.List;
import java.util.Optional;

import com.trading.simulator.persistence.entity.SymbolEntity;

public interface SymbolRepository
{
    void save (SymbolEntity symbolEntity);

    Optional<SymbolEntity> findBySymbol(String symbol);

    List<SymbolEntity> findAll();

    void update(SymbolEntity symbolEntity);

    boolean delete(String symbol);
}
