package com.music.platform.vo;

import lombok.Data;

@Data
public class StatsVO {
    private long userCount;
    private long musicCount;
    private long playCount;
    private long collectCount;
    private long commentCount;
    private long postCount;
    private long pendingMusicCount;
    private long pendingReportCount;
}
