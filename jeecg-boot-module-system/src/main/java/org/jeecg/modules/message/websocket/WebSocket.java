package org.jeecg.modules.message.websocket;

import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.jeecg.common.util.RedisUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import javax.annotation.PostConstruct;
import javax.websocket.*;
import javax.websocket.server.PathParam;
import javax.websocket.server.ServerEndpoint;
import java.io.IOException;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Component
@Slf4j
@ServerEndpoint("/websocket/{userId}") //此注解相当于设置访问URL
public class WebSocket {



    private static RedisUtil redisUtil;
    @Autowired
    private void setRedisUtil(RedisUtil redisUtil){
        WebSocket.redisUtil = redisUtil;
    }

    private static final ConcurrentHashMap<String, WebSocket> USER_SOCKET = new ConcurrentHashMap<>();
    private final String IM_ONLINE_USER_KEY = "SOCKET:ONLINE:USER:";

    @PostConstruct
    public void init() {
    }

    String userId;
    Session session;

    @OnOpen
    public void onOpen(@PathParam("userId") String userId, Session session) {
        log.info("onOpen");
        this.userId = userId;
        this.session = session;
        USER_SOCKET.put(userId, this);
        redisUtil.set(IM_ONLINE_USER_KEY + this.userId,1,20);
        log.info("新用户加入：{}", userId);
    }

    @OnClose
    public void onClose() {
        log.info("onClose");
        if (null != USER_SOCKET.get(this.userId)) {
            USER_SOCKET.remove(this.userId);
        }
        log.info("用户退出：{}", userId);
    }

    @OnMessage
    public void onMessage(String message, Session session) throws IOException {
        JSONObject msg = JSONObject.parseObject(message);
        if("heartbeat".equals(msg.getString("type"))){
            redisUtil.set(IM_ONLINE_USER_KEY + this.userId,1,20);
            return;
        }
        log.info("收到来自用户id为：{}的消息：{}", this.userId, message);
        log.info(msg.toJSONString());
        log.info(msg.getJSONObject("to").toJSONString());
        sendMessageToUser(msg.getJSONObject("to").getString("wzid") + msg.getJSONObject("to").getString("id"), message);
    }

    @OnError
    public void onError(Session session, Throwable error) {
        log.info("用户id为：{}的连接发送错误{}", this.userId, error.getMessage());
        error.printStackTrace();
    }

    public Boolean sendMessageToUser(String userId, String message) {
        log.info("sendMessageToUser: " + userId + "," + message);
        if (USER_SOCKET.containsKey(userId)) {
            WebSocket WS = USER_SOCKET.get(userId);
            try {
                WS.session.getBasicRemote().sendText(message);
            } catch (IOException e) {
                e.printStackTrace();
                log.error(" 给用户id为：{}发送消息失败 {}", userId, e.getMessage());
                return false;
            }
            return true;
        }
        if ("all".equals(userId)) {
            //给所有在线用户发送消息
            for (Map.Entry<String, WebSocket> entry : USER_SOCKET.entrySet()) {
                WebSocket mapValue = entry.getValue();
                try {
                    mapValue.session.getBasicRemote().sendText(message);
                } catch (IOException e) {
                    e.printStackTrace();
                    log.info(" 给用户id为：{}发送消息失败", userId);
                    return false;
                }
            }
        }
        log.info("发送错误：当前连接不包含id为：{}的用户", userId);
        return false;
    }

}