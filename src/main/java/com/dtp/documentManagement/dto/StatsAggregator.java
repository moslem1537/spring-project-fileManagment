package com.dtp.documentManagement.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class StatsAggregator {
    private int users;
    private int folders;
    private int documents;
    private List<String> formats;
    private List<Long> formatsCounts;
}

