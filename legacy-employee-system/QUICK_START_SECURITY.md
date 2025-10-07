# Quick Start - Encrypted Credentials

## ⚠️ FIRST TIME SETUP - REQUIRED

Before running the application, you MUST encrypt the credentials:

```bash
# 1. Compile the system
bash compile.sh

# 2. Run the credential encryption setup (ONE TIME ONLY)
java -cp lib/h2-1.4.200.jar:. com.company.legacy.Security.CredentialSetup

# 3. Run the application
java -cp lib/h2-1.4.200.jar:. com.company.legacy.Main
```

## What This Does

The `CredentialSetup` utility:
- ✅ Encrypts all user passwords using AES-256
- ✅ Creates `config/credentials.encrypted` file
- ✅ Removes plain text password storage
- ✅ Passes security audit requirements

## Default Login Credentials

After setup, login with:
- **Admin:** admin / password123
- **Manager:** manager / manager456
- **HR:** hr / hr789

*These credentials are now encrypted at rest!*

## Production Deployment

For production, set a secure master key:

```bash
# Linux/Mac
export LEGACY_MASTER_KEY="your-very-secure-random-key-minimum-32-chars"

# Windows
set LEGACY_MASTER_KEY=your-very-secure-random-key-minimum-32-chars
```

## Troubleshooting

**Error: "Could not load encrypted credentials file"**
→ Run CredentialSetup first (see step 2 above)

**Error: "Unable to locate a Java Runtime that supports javac"**
→ Install JDK 8 or higher (not just JRE)

**Login fails after setup**
→ Check console for decryption errors
→ Verify config/credentials.encrypted exists

## Security Notes

🔒 **NEVER commit** `config/credentials.encrypted` to Git
🔒 **NEVER share** your LEGACY_MASTER_KEY
🔒 **ALWAYS use** strong master keys in production
🔒 **ROTATE credentials** regularly (every 90 days)

---

For full details, see [SECURITY_AUDIT_FIX.md](SECURITY_AUDIT_FIX.md)
