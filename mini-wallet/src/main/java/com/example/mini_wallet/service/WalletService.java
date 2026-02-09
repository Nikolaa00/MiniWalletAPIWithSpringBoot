package com.example.mini_wallet.service;

import com.example.mini_wallet.dto.request.CreateWalletRequest;
import com.example.mini_wallet.dto.request.UpdateWalletRequest;
import com.example.mini_wallet.dto.respond.WalletResponse;
import com.example.mini_wallet.entity.User;
import com.example.mini_wallet.entity.Wallet;
import com.example.mini_wallet.exception.ResourceNotFoundException;
import com.example.mini_wallet.repository.UserRepository;
import com.example.mini_wallet.repository.WalletRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class WalletService {

    private final WalletRepository walletRepository;
    private final UserRepository userRepository;

    @Transactional
    public WalletResponse createWallet(CreateWalletRequest request) {
        // Find user or throw exception
        User user = userRepository.findById(request.getUserId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "User not found with id: " + request.getUserId()));

        Wallet wallet = Wallet.builder()
                .balance(request.getBalance())
                .currency(request.getCurrency())
                .user(user)
                .build();

        Wallet savedWallet = walletRepository.save(wallet);
        return mapToWalletResponse(savedWallet);
    }

    @Transactional(readOnly = true)
    public List<WalletResponse> getAllWallets() {
        return walletRepository.findAll().stream()
                .map(this::mapToWalletResponse)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public WalletResponse getWalletById(Long id) {
        Wallet wallet = walletRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Wallet not found with id: " + id));
        return mapToWalletResponse(wallet);
    }


    @Transactional
    public WalletResponse updateWallet(Long id, UpdateWalletRequest request) {
        Wallet wallet = walletRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Wallet not found with id: " + id));

        wallet.setBalance(request.getBalance());
        wallet.setCurrency(request.getCurrency());

        Wallet updatedWallet = walletRepository.save(wallet);
        return mapToWalletResponse(updatedWallet);
    }

    @Transactional
    public void deleteWallet(Long id) {
        if (!walletRepository.existsById(id)) {
            throw new ResourceNotFoundException("Wallet not found with id: " + id);
        }
        walletRepository.deleteById(id);
    }

    private WalletResponse mapToWalletResponse(Wallet wallet) {
        WalletResponse.UserInfo userInfo = WalletResponse.UserInfo.builder()
                .id(wallet.getUser().getId())
                .email(wallet.getUser().getEmail())
                .build();

        return WalletResponse.builder()
                .id(wallet.getId())
                .balance(wallet.getBalance())
                .currency(wallet.getCurrency())
                .user(userInfo)
                .build();
    }
}