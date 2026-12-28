# Invoice Management System

A desktop application for building invoices: it manages a product catalog, adds line items to an invoice, and applies fixed or percentage discounts. The source code and identifiers are in Spanish.

## Stack

- Java
- Swing (desktop GUI)

## Structure

- `src/GUI`: Swing windows (startup, invoice, product reference).
- `src/Logica`: domain logic (products, invoice, discounts, repository).

## Run

Launch `Logica.Launcher`.

## Learning outcomes

This project demonstrates Swing, object-oriented domain modeling, and fixed/percentage discount behavior.

## Command-line quick start

From the repository root with a Java JDK installed:

**Windows (PowerShell)**

```powershell
javac -encoding UTF-8 -d out (Get-ChildItem -Recurse -Filter *.java -Path src).FullName
java -cp "out;src" Logica.Launcher
```

**Linux / macOS**

```bash
javac -encoding UTF-8 -d out $(find src -name "*.java")
java -cp "out:src" Logica.Launcher
```

Run in a graphical desktop environment. Explore the product catalog, add items and apply each discount type.
