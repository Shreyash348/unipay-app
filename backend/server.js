require('dotenv').config();
const express = require('express');
const { ethers } = require('ethers');
const cors = require('cors');

const app = express();
const PORT = process.env.PORT || 3000;

// Middleware
app.use(cors());
app.use(express.json());

// Environment Variables
const RPC_URL = process.env.RPC_URL;
const PRIVATE_KEY = process.env.PRIVATE_KEY;
const TOKEN_CONTRACT_ADDRESS = process.env.TOKEN_CONTRACT_ADDRESS;

// ABI for ERC-20 Token (Standard Transfer and BalanceOf)
const ERC20_ABI = [
    "function transfer(address to, uint256 amount) public returns (bool)",
    "function balanceOf(address owner) public view returns (uint256)",
    "function decimals() public view returns (uint8)",
    "function symbol() public view returns (string)"
];

// Setup Provider and Wallet
const provider = new ethers.JsonRpcProvider(RPC_URL);
const wallet = new ethers.Wallet(PRIVATE_KEY, provider);
const tokenContract = new ethers.Contract(TOKEN_CONTRACT_ADDRESS, ERC20_ABI, wallet);

// Mock Database: Handle -> Wallet Address mapping
// In a real app, this would be fetched from Firestore/MongoDB
const handleToAddressMap = {
    "@satoshi": "0x742d35Cc6634C0532925a3b844Bc454e4438f44e",
    "@unipay_admin": "0x1234567890123456789012345678901234567890",
    "@patil": "0x5FbDB2315678afecb367f032d93F642f64180aa3" // Replace with actual test addresses
};

/**
 * @route POST /api/create-wallet
 * @desc Generate a new Web3 wallet for a user
 */
app.post('/api/create-wallet', async (req, res) => {
    try {
        const { uid } = req.body;
        console.log(`Creating wallet for user: ${uid}`);

        // Generate a new random wallet
        const newWallet = ethers.Wallet.createRandom();

        // In a real app, you would save the newWallet.privateKey securely (e.g. encrypted in DB)
        // For this demo, we just return the address.

        console.log(`New wallet generated: ${newWallet.address}`);

        res.json({
            success: true,
            walletAddress: newWallet.address
        });
    } catch (error) {
        console.error("Wallet Creation Error:", error);
        res.status(500).json({ success: false, error: "Failed to create wallet" });
    }
});

/**
 * @route POST /api/send
 * @desc Send ERC20 tokens to a handle or direct address
 */
app.post('/api/send', async (req, res) => {
    const { toHandle, amount, toAddress } = req.body;

    try {
        let recipientAddress = toAddress;

        // Resolve handle if provided
        if (toHandle && toHandle.startsWith('@')) {
            recipientAddress = handleToAddressMap[toHandle.toLowerCase()];
            if (!recipientAddress) {
                return res.status(404).json({ success: false, error: "User handle not found" });
            }
        }

        if (!ethers.isAddress(recipientAddress)) {
            return res.status(400).json({ success: false, error: "Invalid recipient address" });
        }

        console.log(`Processing payment: ${amount} tokens to ${recipientAddress}...`);

        // Fetch decimals (usually 6 for USDC/USDT)
        const decimals = await tokenContract.decimals();
        const amountInWei = ethers.parseUnits(amount.toString(), decimals);

        // Estimate Gas
        const gasLimit = await tokenContract.transfer.estimateGas(recipientAddress, amountInWei);

        // Execute Transaction
        const tx = await tokenContract.transfer(recipientAddress, amountInWei, {
            gasLimit: (gasLimit * 120n) / 100n // Add 20% buffer to gas
        });

        console.log(`Transaction Sent! Hash: ${tx.hash}`);

        // Wait for confirmation (1 block)
        const receipt = await tx.wait();

        res.json({
            success: true,
            txHash: receipt.hash,
            status: "confirmed",
            recipient: recipientAddress,
            amount: amount
        });

    } catch (error) {
        console.error("Transaction Error:", error);
        res.status(500).json({
            success: false,
            error: error.reason || error.message || "Blockchain transaction failed"
        });
    }
});

/**
 * @route GET /api/balance/:handleOrAddress
 * @desc Get token balance for a user
 */
app.get('/api/balance/:handleOrAddress', async (req, res) => {
    let target = req.params.handleOrAddress;
    let address = target;

    try {
        if (target.startsWith('@')) {
            address = handleToAddressMap[target.toLowerCase()];
            if (!address) return res.status(404).json({ error: "Handle not found" });
        }

        const decimals = await tokenContract.decimals();
        const symbol = await tokenContract.symbol();
        const rawBalance = await tokenContract.balanceOf(address);
        const formattedBalance = ethers.formatUnits(rawBalance, decimals);

        res.json({
            address,
            balance: formattedBalance,
            symbol: symbol
        });
    } catch (error) {
        res.status(500).json({ error: "Failed to fetch balance" });
    }
});

/**
 * @route GET /api/transactions/:address
 * @desc Placeholder for Transaction History
 */
app.get('/api/transactions/:address', async (req, res) => {
    // For a hackathon, we can return mock history or use an explorer API (Polygonscan)
    res.json([
        { type: 'send', amount: '10.5', date: new Date().toISOString(), status: 'completed' },
        { type: 'receive', amount: '50.0', date: new Date().toISOString(), status: 'completed' }
    ]);
});

app.listen(PORT, () => {
    console.log(`UniPay Backend running on http://localhost:${PORT}`);
    console.log(`Connected to RPC: ${RPC_URL}`);
    console.log(`Monitoring Token: ${TOKEN_CONTRACT_ADDRESS}`);
});
