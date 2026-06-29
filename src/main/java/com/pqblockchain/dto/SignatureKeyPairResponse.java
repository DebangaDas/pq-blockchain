package com.pqblockchain.dto;


import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class SignatureKeyPairResponse {

    private String algorithm;
    private String publicKey;
    private String privateKey;
}
