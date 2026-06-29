package com.pqblockchain.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.util.List;

@Data
@AllArgsConstructor
public class VerifyBlockchainListResponse {

    private Boolean blockchainValid;

    private List<VerifyBlockchainResponse> blockchain;

}