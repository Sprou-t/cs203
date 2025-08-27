# Environment Setup Guide

This guide covers the general prerequisites and tools needed for CS203 project development.

## In This Guide

- [Prerequisites](#️-prerequisites)
- [Development Tools](#-development-tools)
- [Version Control Setup](#-version-control-setup)
- [Database Tools](#️-database-tools)
- [Testing & API Tools](#-testing--api-tools)
- [Verification Steps](#-verification-steps)
- [Troubleshooting](#-troubleshooting)

---

## 🛠️ **Prerequisites**

### **Required Software**

#### **Java Development Kit 17+**

- **Download:** [OpenJDK 17](https://openjdk.org/projects/jdk/17/) or [Oracle JDK 17](https://www.oracle.com/java/technologies/javase/jdk17-archive-downloads.html)
- **Verify Installation:**
  ```bash
  java --version
  # Should show: openjdk 17.x.x or java version "17.x.x"
  ```

#### **Apache Maven 3.6+**

- **Download:** [Maven](https://maven.apache.org/download.cgi)
- **Verify Installation:**
  ```bash
  mvn --version
  # Should show: Apache Maven 3.x.x
  ```

#### **Git**

- **Download:** [Git](https://git-scm.com/downloads)
- **Verify Installation:**
  ```bash
  git --version
  # Should show: git version 2.x.x
  ```

### **Recommended IDE**

#### **Visual Studio Code (Recommended)**

- **Download:** [VS Code](https://code.visualstudio.com/)
- **Required Extensions:**
  - Extension Pack for Java (Microsoft)
  - Spring Boot Extension Pack (VMware)
  - PostgreSQL (Chris Kolkman) - for database access

#### **IntelliJ IDEA (Alternative)**

- **Download:** [IntelliJ IDEA](https://www.jetbrains.com/idea/)
- **Community Edition** is sufficient for this project
- **Built-in support** for Spring Boot and Maven

## 🔧 **Development Tools**

### **API Testing**

- **Postman:** [Download](https://www.postman.com/downloads/) - for testing REST endpoints
- **curl:** Usually pre-installed on macOS/Linux, available for Windows

### **Database Access**

- **pgAdmin:** [Download](https://www.pgadmin.org/download/) - PostgreSQL GUI tool
- **VS Code PostgreSQL Extension** - integrated database access

### **Version Control**

- **GitHub Account:** Required for project collaboration
- **Git Credentials:** Set up SSH keys or personal access tokens

## 🌐 **Network Requirements**

### **Internet Access**

- **Maven Dependencies:** Download Java libraries and Spring Boot dependencies
- **Database Connection:** Access to AWS RDS PostgreSQL instance
- **External APIs:** Connect to WITS API for trade data

### **Firewall/Security**

- **Port 8080:** For local Spring Boot application
- **Port 5432:** For PostgreSQL database connections
- **HTTPS Access:** For external API calls and dependency downloads

## 💻 **Operating System Specific Setup**

### **Windows**

```bash
# Using Chocolatey (optional package manager)
choco install openjdk17 maven git vscode

# Or download manually from official websites
```

### **macOS**

```bash
# Using Homebrew
brew install openjdk@17 maven git
brew install --cask visual-studio-code

# Set JAVA_HOME
echo 'export JAVA_HOME=$(/usr/libexec/java_home -v 17)' >> ~/.zshrc
```

### **Linux (Ubuntu/Debian)**

```bash
# Install packages
sudo apt update
sudo apt install openjdk-17-jdk maven git

# Install VS Code
wget -qO- https://packages.microsoft.com/keys/microsoft.asc | gpg --dearmor > packages.microsoft.gpg
sudo install -o root -g root -m 644 packages.microsoft.gpg /etc/apt/trusted.gpg.d/
echo "deb [arch=amd64,arm64,armhf signed-by=/etc/apt/trusted.gpg.d/packages.microsoft.gpg] https://packages.microsoft.com/repos/code stable main" | sudo tee /etc/apt/sources.list.d/vscode.list
sudo apt update
sudo apt install code
```

## 🔐 **Security Considerations**

### **Environment Variables**

- **Never commit sensitive data** like passwords or API keys
- **Use .env files** for local development (add to .gitignore)
- **Use environment variables** for production deployments

### **Git Configuration**

```bash
# Set up your identity
git config --global user.name "Your Name"
git config --global user.email "your.email@example.com"

# Set up credential helper (Windows)
git config --global credential.helper manager-core

# Set up credential helper (macOS)
git config --global credential.helper osxkeychain
```

## ✅ **Verification Checklist**

Before proceeding to backend setup, verify:

- [ ] Java 17+ installed and working (`java --version`)
- [ ] Maven 3.6+ installed and working (`mvn --version`)
- [ ] Git installed and configured (`git --version`)
- [ ] IDE installed (VS Code or IntelliJ) with Java extensions
- [ ] Internet connection available for downloads
- [ ] GitHub account set up for collaboration

## 🔗 **Next Steps**

Once you have the general environment set up:

1. **Backend Development:** Go to [Backend Setup Guide](../backend/getting-started/setup-guide.md)
2. **Database Access:** Follow [Database Setup Guide](../backend/getting-started/database-setup.md)
3. **Team Collaboration:** Review [Git Workflow](git-workflow.md)

## 🆘 **Troubleshooting**

### **Java Issues**

- **JAVA_HOME not set:** Add JAVA_HOME environment variable pointing to JDK installation
- **Wrong Java version:** Ensure Java 17+ is in your PATH
- **Permission issues:** Run terminal/command prompt as administrator

### **Maven Issues**

- **Maven not found:** Add Maven bin directory to your PATH
- **Repository issues:** Delete ~/.m2/repository and run `mvn clean install`
- **Proxy issues:** Configure Maven proxy settings if behind corporate firewall

### **Git Issues**

- **Authentication failed:** Set up SSH keys or personal access tokens
- **Line ending issues:** Configure git to handle line endings properly
- **Proxy issues:** Configure git proxy settings if needed

---

**Environment ready? Move on to [Backend Setup](../backend/getting-started/setup-guide.md)! 🚀**
