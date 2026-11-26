package com.coolcoder.transaction_service.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import com.coolcoder.transaction_service.service.WalletCommunicationService;

@RestController
public class TransactionController {
	
	private final WalletCommunicationService walletCommunicationService;
	
	public TransactionController(WalletCommunicationService walletCommunicationService) {
		this.walletCommunicationService = walletCommunicationService;
	}
	
	@GetMapping("/api/transactions/wallet-status")
	public String getWalletStatus() {
		return walletCommunicationService.getWalletStatus();
	}
	
	@GetMapping("/api/transactions/wallet-balance")
	public String getWalletBalance() {
		return walletCommunicationService.getWalletBalance();
	}

	@GetMapping("/api/transactions/status")
	public String getStatus() {
		return "Transaction Service is running!";
	}
}
