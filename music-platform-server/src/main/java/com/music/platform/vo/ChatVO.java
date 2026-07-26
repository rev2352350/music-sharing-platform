package com.music.platform.vo;

import lombok.Data;

@Data
public class ChatVO {
    private Long friendId;
    private String friendName;
    private String friendAvatar;
    private String lastMessage;
    private String lastTime;
    private int unreadCount;
}
