package com.coolcoder.wallet_service.controller;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class WalletController {
	
	@Value("${server.port}")
	private String port;

	@GetMapping("/api/wallets/status")
	public String getStatus() {
		return "Wallet Service is running on port: " + port;
	}
	
	@GetMapping("/api/wallets/balance")
	public String getBalance() {
		return "Wallet balance: 100";
	}
	
	
}
