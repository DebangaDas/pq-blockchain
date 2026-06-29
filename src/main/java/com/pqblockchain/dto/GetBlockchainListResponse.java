package com.pqblockchain.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.util.List;

@Data
@AllArgsConstructor
public class GetBlockchainListResponse {

    private List<GetBlockchainResponse> blockchain;

}