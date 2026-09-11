package com.flowsync.notification;
import org.springframework.data.mongodb.repository.MongoRepository;
public interface NotificationRepository extends MongoRepository<Notification,String>{
 boolean existsByUserIdAndEffectKey(String userId,String effectKey);
}
