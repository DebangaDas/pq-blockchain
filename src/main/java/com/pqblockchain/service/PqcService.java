package com.pqblockchain.service;

import com.pqblockchain.dto.*;
import com.pqblockchain.entity.BlockEntity;
import com.pqblockchain.entity.TransactionEntity;
import com.pqblockchain.entity.UserEntity;
import com.pqblockchain.repository.BlockRepository;
import com.pqblockchain.repository.TransactionRepository;
import com.pqblockchain.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.bouncycastle.pqc.jcajce.provider.BouncyCastlePQCProvider;
import org.springframework.stereotype.Service;


import org.bouncycastle.pqc.jcajce.spec.DilithiumParameterSpec;

import java.security.PublicKey;


import java.security.*;
import java.security.spec.InvalidKeySpecException;
import java.security.spec.PKCS8EncodedKeySpec;
import java.security.spec.X509EncodedKeySpec;
import java.time.LocalDateTime;
import java.util.*;

@Service
@RequiredArgsConstructor
public class PqcService {

    private final UserRepository userRepository;

    private final TransactionRepository transactionRepository;

    private final BlockRepository blockRepository;

    static {
        Security.addProvider(new BouncyCastlePQCProvider()
        );
    }

    public SignatureKeyPairResponse generateSignatureKeyPair() throws NoSuchAlgorithmException, NoSuchProviderException, InvalidAlgorithmParameterException {

        KeyPairGenerator generator = KeyPairGenerator.getInstance("Dilithium", "BCPQC");

        generator.initialize(DilithiumParameterSpec.dilithium3);

        KeyPair keyPair = generator.generateKeyPair();

        String publicKey = Base64.getEncoder().encodeToString(keyPair.getPublic().getEncoded());

        String privateKey = Base64.getEncoder().encodeToString(keyPair.getPrivate().getEncoded());

        return new SignatureKeyPairResponse("ML-DSA (Dilithium-3)", publicKey, privateKey);
    }

    private PublicKey convertToSignaturePublicKey(String publicKeyString) throws NoSuchAlgorithmException, NoSuchProviderException, InvalidKeySpecException {

        byte[] keyBytes = Base64.getDecoder().decode(publicKeyString);

        X509EncodedKeySpec keySpec = new X509EncodedKeySpec(keyBytes);

        KeyFactory keyFactory = KeyFactory.getInstance("Dilithium", "BCPQC");

        return keyFactory.generatePublic(keySpec);
    }

    private PrivateKey convertToSignaturePrivateKey(String privateKeyString) throws NoSuchAlgorithmException, NoSuchProviderException, InvalidKeySpecException {

        byte[] keyBytes = Base64.getDecoder().decode(privateKeyString);

        PKCS8EncodedKeySpec keySpec = new PKCS8EncodedKeySpec(keyBytes);

        KeyFactory keyFactory = KeyFactory.getInstance("Dilithium", "BCPQC");

        return keyFactory.generatePrivate(keySpec);
    }

    public SignResponse sign(SignRequest request) throws NoSuchAlgorithmException, InvalidKeySpecException, NoSuchProviderException, InvalidKeyException, SignatureException {

        PrivateKey privateKey = convertToSignaturePrivateKey(request.getSenderPrivateKey());

        Signature signature = Signature.getInstance("Dilithium", "BCPQC");

        signature.initSign(privateKey);

        signature.update(request.getMessage().getBytes());

        byte[] signatureBytes = signature.sign();

        String signatureString = Base64.getEncoder().encodeToString(signatureBytes);

        return new SignResponse(signatureString);
    }

    public VerifyResponse verify(VerifyRequest request) throws NoSuchAlgorithmException, InvalidKeySpecException, NoSuchProviderException, InvalidKeyException, SignatureException {

        PublicKey publicKey = convertToSignaturePublicKey(request.getSenderPublicKey());

        Signature signature = Signature.getInstance("Dilithium", "BCPQC");

        signature.initVerify(publicKey);

        signature.update(request.getMessage().getBytes());

        byte[] signatureBytes = Base64.getDecoder().decode(request.getSignature());

        boolean valid = signature.verify(signatureBytes);

        return new VerifyResponse(valid);
    }


    public CreateUserResponse createUser(CreateUserRequest request) throws InvalidAlgorithmParameterException, NoSuchAlgorithmException, NoSuchProviderException {

        SignatureKeyPairResponse signatureKeys = generateSignatureKeyPair();

        UserEntity user = UserEntity.builder().username(request.getUsername())
                .signaturePublicKey(signatureKeys.getPublicKey())
                .signaturePrivateKey(signatureKeys.getPrivateKey())
                .createdAt(LocalDateTime.now())
                .build();

        UserEntity savedUser = userRepository.save(user);

        return new CreateUserResponse(savedUser.getId(), savedUser.getUsername());

    }

    public GetUserResponse getUser(GetUserRequest request){

        Optional<UserEntity> user = userRepository.findByUsername(request.getUsername());

        if(user.isPresent()){

            UserEntity foundUser = user.get();
            return new GetUserResponse(foundUser.getId(), foundUser.getUsername());
        }

        throw new RuntimeException("User Not Found");
    }

    public GetAllUsersResponse getAllUsers(){

        List<UserEntity> users = userRepository.findAll();

        List<String> usernames = new ArrayList<>();

        for (UserEntity user : users){
            usernames.add(user.getUsername());
        }

        return new GetAllUsersResponse(usernames);
    }


    private String calculateHash(String data) throws NoSuchAlgorithmException {

        MessageDigest messageDigest = MessageDigest.getInstance("SHA-256");

        byte[] hashBytes = messageDigest.digest(data.getBytes());

        StringBuilder hash = new StringBuilder();

        for (byte b : hashBytes){
            hash.append(String.format("%02x", b));
        }

        return hash.toString();
    }


    public CreateTransactionResponse createTransaction(CreateTransactionRequest request) throws NoSuchAlgorithmException, InvalidKeySpecException, SignatureException, NoSuchProviderException, InvalidKeyException {

        Optional<UserEntity> senderUser = userRepository.findByUsername(request.getSender());

        if(senderUser.isEmpty()){
            throw new RuntimeException("User Not Found");
        }

        LocalDateTime timeStamp = LocalDateTime.now().withNano(0);

        String transactionData = request.getSender() + "|" + request.getReceiver() + "|" + request.getAmount();

        SignRequest signRequest = new SignRequest(transactionData, senderUser.get().getSignaturePrivateKey());

        SignResponse signResponse = sign(signRequest);

        TransactionEntity transaction = TransactionEntity.builder()
                .sender(request.getSender())
                .receiver(request.getReceiver())
                .amount(request.getAmount())
                .signature(signResponse.getSignature())
                .timestamp(timeStamp)
                .build();

        TransactionEntity savedTransaction = transactionRepository.save(transaction);

        Optional<BlockEntity> latestBlock = blockRepository.findTopByOrderByIdDesc();

        String previousHash;

        if (latestBlock.isPresent()){
            previousHash = latestBlock.get().getCurrentHash();
        }
        else
            previousHash = "000000";

        String blockData = previousHash
                +savedTransaction.getSender()
                +savedTransaction.getReceiver()
                +savedTransaction.getAmount()
                +savedTransaction.getTimestamp();

        String currentHash = calculateHash(blockData);

        System.out.println("CREATE BLOCK DATA : " + blockData);
        System.out.println("CREATE HASH       : " + calculateHash(blockData));
        System.out.println("--------------------------------");

        BlockEntity block = BlockEntity.builder()
                .previousHash(previousHash)
                .currentHash(currentHash)
                .transaction(savedTransaction)
                .timestamp(timeStamp)
                .build();

        blockRepository.save(block);

        return new CreateTransactionResponse("Transaction Added to BlockChain Successfully");

    }

    public GetBlockchainListResponse getBlockchain(){

        List<BlockEntity> blocks = blockRepository.findAll();

        List<GetBlockchainResponse> blockchain = new ArrayList<>();

        for (BlockEntity b : blocks){

            GetBlockchainResponse response = new GetBlockchainResponse(
                    b.getId(),
                    b.getPreviousHash(),
                    b.getCurrentHash(),
                    b.getTransaction().getSender(),
                    b.getTransaction().getReceiver(),
                    b.getTransaction().getAmount(),
                    b.getTransaction().getSignature(),
                    b.getTimestamp().toString());

            blockchain.add(response);
        }

        return new GetBlockchainListResponse(blockchain);
    }

    public VerifyBlockchainListResponse verifyBlockchain() throws NoSuchAlgorithmException, InvalidKeySpecException, SignatureException, NoSuchProviderException, InvalidKeyException {

        List<BlockEntity> blocks = blockRepository.findAllByOrderByIdAsc();

        List<VerifyBlockchainResponse> blockchain = new ArrayList<>();

        boolean blockchainValid = true;

        for (int i = 0; i < blocks.size(); i++) {

            BlockEntity block = blocks.get(i);

            Optional<UserEntity> senderUser = userRepository.findByUsername(block.getTransaction().getSender());

            if (senderUser.isEmpty()){
                throw new RuntimeException("Sender Not Found");
            }

            String transactionData = block.getTransaction().getSender()
                    + "|" + block.getTransaction().getReceiver()
                    + "|" + block.getTransaction().getAmount();

            VerifyRequest verifyRequest = new VerifyRequest(transactionData,
                    block.getTransaction().getSignature(),
                    senderUser.get().getSignaturePublicKey());

            VerifyResponse verifyResponse = verify(verifyRequest);

            boolean signatureValid = verifyResponse.getValid();

            String blockData = block.getPreviousHash()
                    +block.getTransaction().getSender()
                    +block.getTransaction().getReceiver()
                    +block.getTransaction().getAmount()
                    +block.getTransaction().getTimestamp();

            String calculatedHash = calculateHash(blockData);

            System.out.println("Stored Hash     : " + block.getCurrentHash());
            System.out.println("Calculated Hash : " + calculatedHash);
            System.out.println("Block Data      : " + blockData);
            System.out.println("-----------------------------------------");

            boolean hashValid = calculatedHash.equals(block.getCurrentHash());

            VerifyBlockchainResponse response = new VerifyBlockchainResponse(
                    block.getId(),
                    block.getTransaction().getSender(),
                    block.getTransaction().getReceiver(),
                    block.getTransaction().getAmount(),
                    signatureValid, hashValid);

            blockchain.add(response);

            if(!signatureValid || !hashValid){
                blockchainValid = false;
            }

            if(i>0){
                BlockEntity previousBlock = blocks.get(i-1);

                if(!previousBlock.getCurrentHash().equals(block.getPreviousHash())){
                    blockchainValid = false;
                }
            }
        }

        return new VerifyBlockchainListResponse(blockchainValid, blockchain);
    }
}
