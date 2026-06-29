package com.pqblockchain.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.util.List;

@Data
@AllArgsConstructor
public class GetAllUsersResponse {

    private List<String> usernames;
}
