package com.bank.cards.favorite;

import com.bank.cards.favorite.FavoriteCard;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface FavoriteCardRepository extends JpaRepository<FavoriteCard, Long> {

    List<FavoriteCard> findAllByClientId(long clientId);

    boolean existsByClientIdAndCardId(long clientId, long cardId);

    void deleteByClientIdAndCardId(long clientId, long cardId);
}
