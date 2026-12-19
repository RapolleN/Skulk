package com.skulk.cms.domain.util.enums;

public enum ChannelType {
    PUBLIC("Public"),
    GROUP("Group"),
    PRIVATE("Private");

    private final String channel;

    ChannelType(String channel) {this.channel = channel;}

    public String getChannel() {
        return channel;
    }
}
