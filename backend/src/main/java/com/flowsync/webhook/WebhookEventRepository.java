package com.flowsync.webhook;
import org.springframework.data.mongodb.repository.MongoRepository;
public interface WebhookEventRepository extends MongoRepository<WebhookEvent,String>{
 boolean existsByDeliveryId(String deliveryId);
}
