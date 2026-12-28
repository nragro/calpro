# Cal Pro Security & Privacy Blueprint

## Security Controls
1. **App Lock:** `BiometricPrompt` and PIN overlay.
2. **FLAG_SECURE:** Blocks screenshots and recents previews on sensitive financial/farm screens.
3. **Encrypted Backups:** AES-256-GCM encryption with PBKDF2 passphrase key derivation.
4. **Offline Local Storage:** Room database & DataStore preferences stay 100% on the device.
