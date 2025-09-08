# Lagrange Polynomial Solver

This Java program solves polynomial equations using Lagrange interpolation to find the constant term 'c' from given roots.

## Features

- Reads polynomial data from JSON files
- Supports multiple number bases (2-36)
- Handles large numbers using BigInteger
- Comprehensive error handling
- Command-line interface

## Usage

```bash
# Compile the program
javac LagrangePolynomial.java

# Run with a JSON file
java LagrangePolynomial <json_file_path>

# Example
java LagrangePolynomial test1.json
```

Output: prints only the constant term c (e.g., -9)

Note for PowerShell users: run commands on separate lines (no `&&`).

## JSON Format

The JSON file should contain:

```json
{
  "keys": {
    "n": 4,    // Number of roots provided
    "k": 3     // Minimum roots required (k = m + 1, where m is polynomial degree)
  },
  "1": {
    "base": "10",
    "value": "4"
  },
  "2": {
    "base": "2", 
    "value": "111"
  },
  "3": {
    "base": "10",
    "value": "12"
  }
}
```

## Test Cases

### Test Case 1
- **File**: test1.json
- **Expected Result**: Constant term (c) = -9

### Test Case 2  
- **File**: test2.json
- **Expected Result**: Constant term (c) = 995085094601491

## Algorithm

The program uses Lagrange interpolation to find the constant term of a polynomial:

1. Reads roots from JSON file
2. Converts roots from various bases to decimal
3. Applies Lagrange interpolation formula at x=0
4. Returns the constant term 'c'

## Error Handling

- Validates JSON structure
- Checks for required fields
- Validates number bases (2-36)
- Handles file not found errors
- Validates number formats

## Requirements

- Java 8 or higher
- No external dependencies required
