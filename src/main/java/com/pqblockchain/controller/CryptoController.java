package com.pqblockchain.controller;

import com.pqblockchain.dto.*;
import com.pqblockchain.service.PqcService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.security.*;
import java.security.spec.InvalidKeySpecException;

@RestController
@RequestMapping("/crypto")
@RequiredArgsConstructor
@CrossOrigin(origins = "http://localhost:5173")
public class CryptoController {
    private final PqcService pqcService;

    @PostMapping("/generateSignatureKeyPair")
    public SignatureKeyPairResponse generateSignatureKeypair() throws InvalidAlgorithmParameterException, NoSuchAlgorithmException, NoSuchProviderException {
        return pqcService.generateSignatureKeyPair();
    }

    @PostMapping("/sign")
    public SignResponse sign(@RequestBody SignRequest request) throws NoSuchAlgorithmException, InvalidKeySpecException, SignatureException, NoSuchProviderException, InvalidKeyException {
        return pqcService.sign(request);
    }

    @PostMapping("/verify")
    public VerifyResponse verify(@RequestBody VerifyRequest request) throws NoSuchAlgorithmException, InvalidKeySpecException, SignatureException, NoSuchProviderException, InvalidKeyException {
        return pqcService.verify(request);
    }

    @PostMapping("/createUser")
    public CreateUserResponse createUser(@RequestBody CreateUserRequest request) throws InvalidAlgorithmParameterException, NoSuchAlgorithmException, NoSuchProviderException {
        return pqcService.createUser(request);
    }

    @PostMapping("/getUser")
    public GetUserResponse getUser(@RequestBody GetUserRequest request){
        return pqcService.getUser(request);
    }

    @GetMapping("/getAllUsers")
    public GetAllUsersResponse getAllUsers(){
        return pqcService.getAllUsers();
    }

    @PostMapping("/createTransaction")
    public CreateTransactionResponse createTransaction(@RequestBody CreateTransactionRequest request) throws NoSuchAlgorithmException, InvalidKeySpecException, SignatureException, NoSuchProviderException, InvalidKeyException {
        return pqcService.createTransaction(request);
    }

    @GetMapping("/getBlockchain")
    public GetBlockchainListResponse getBlockchain(){
        return pqcService.getBlockchain();
    }

    @GetMapping("/verifyBlockchain")
    public VerifyBlockchainListResponse verifyBlockchain() throws NoSuchAlgorithmException, InvalidKeySpecException, SignatureException, NoSuchProviderException, InvalidKeyException {
        return pqcService.verifyBlockchain();

    }
}
