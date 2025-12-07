package com.revdau.mcm.service;

import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;

import com.revdau.mcm.config.WebSocketConfig;

import lombok.extern.slf4j.Slf4j;

@Service
@Slf4j
@RequiredArgsConstructor
public class WebSocketService {

	private final SimpMessagingTemplate messagingTemplate;
	
	public void sendMsgToUserQueue(String userId, String message) {
		String queue = WebSocketConfig.PRIVATE_QUEUE;
		messagingTemplate.convertAndSendToUser(userId, queue, message);
		log.debug("Message : {} sent to user : {}, queue : {}", message, userId, queue);
	}
	
	public void sendMsgToUsersEventQueue(String userId, String eventId, String message) {
		String eventQueue = WebSocketConfig.EVENT_QUEUE + "/" + eventId;
		messagingTemplate.convertAndSendToUser(userId, eventQueue, message);
		log.debug("Message : {} sent to user : {}, queue : {}", message, userId, eventQueue);
	}
	
	/**
	 * 
	 * @param tenantId
	 * @param message
	 */
	public void broadcastMsgToTenant(String tenantId, String message) {
		String topicName = WebSocketConfig.DEST_TOPIC + "/" + tenantId;
		sendMessageToqueue(topicName, message);
	}
	
	/**
	 * 
	 * @param tenantId
	 * @param sessionId
	 * @param message
	 */
	public void sendMsgToSession(String tenantId, String sessionId, String message) {
		String queueName = WebSocketConfig.DEST_QUEUE + "/" + tenantId + "/"+ sessionId;
		sendMessageToqueue(queueName, message);
	}
	
	/**
	 * 
	 * @param tenantId
	 * @param sessionId
	 * @param eventId
	 * @param message
	 */
	public void sendMsgToEventQueue(String tenantId, String sessionId, String eventId, String message) {
		String queueName = WebSocketConfig.DEST_QUEUE + "/" + tenantId + "/"+ sessionId + "/" + eventId;
		sendMessageToqueue(queueName, message);
	}
	
	private void sendMessageToqueue(String queue, String message) {
		messagingTemplate.convertAndSend(queue, message);
		log.debug("Message : {} sent to queue : {}", message, queue);
	}
}
