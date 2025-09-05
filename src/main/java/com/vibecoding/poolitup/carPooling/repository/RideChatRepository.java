package com.vibecoding.poolitup.carPooling.repository;

import com.vibecoding.poolitup.carPooling.model.RideChat;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface RideChatRepository extends JpaRepository<RideChat, Long> {

    @Query("SELECT rc FROM RideChat rc WHERE rc.ride.id = :rideId ORDER BY rc.sentAt ASC")
    List<RideChat> findByRideIdOrderBySentAtAsc(@Param("rideId") Long rideId);

    @Query("SELECT rc FROM RideChat rc WHERE rc.ride.id = :rideId AND " +
           "((rc.sender.id = :userId) OR (rc.receiver.id = :userId)) ORDER BY rc.sentAt ASC")
    List<RideChat> findChatsByRideAndUser(@Param("rideId") Long rideId, @Param("userId") Long userId);

    @Query("SELECT COUNT(rc) FROM RideChat rc WHERE rc.receiver.id = :userId AND rc.isRead = false")
    long countUnreadChatsByUser(@Param("userId") Long userId);

    @Query("SELECT rc FROM RideChat rc WHERE rc.receiver.id = :userId AND rc.isRead = false")
    List<RideChat> findUnreadChatsByUser(@Param("userId") Long userId);

    @Query("SELECT rc FROM RideChat rc WHERE (rc.sender.id = :userId OR rc.receiver.id = :userId) ORDER BY rc.sentAt ASC")
    List<RideChat> findChatsByUser(@Param("userId") Long userId);
}
