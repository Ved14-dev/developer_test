#include <iostream>
#include <vector>
#include <cmath>

using namespace std;

// Calculate the number of parity bits required for m data bits
int calculateParityBits(int m) {
    int r = 0;
    while (pow(2, r) < (m + r + 1)) {
        r++;
    }
    return r;
}

// Generate Hamming Code from original data
vector<int> generateHammingCode(const vector<int>& data) {
    int m = data.size();
    int r = calculateParityBits(m);
    int totalLen = m + r;

    vector<int> code(totalLen + 1, 0); // 1-based indexing

    // Place data bits into positions that are NOT powers of 2
    int dataIdx = 0;
    for (int i = 1; i <= totalLen; ++i) {
        if ((i & (i - 1)) != 0) { // Check if 'i' is not a power of 2
            code[i] = data[dataIdx++];
        }
    }

    // Calculate parity bits using even parity
    for (int i = 0; i < r; ++i) {
        int parityPos = pow(2, i);
        int parityVal = 0;

        for (int j = 1; j <= totalLen; ++j) {
            if (j & parityPos) {
                if (j != parityPos) {
                    parityVal ^= code[j];
                }
            }
        }
        code[parityPos] = parityVal;
    }

    return code;
}

// Detect and correct single-bit errors in received code
void detectAndCorrect(vector<int>& receivedCode, int r) {
    int totalLen = receivedCode.size() - 1;
    int errorPos = 0;

    // Recalculate parity bits (Syndrome calculation)
    for (int i = 0; i < r; ++i) {
        int parityPos = pow(2, i);
        int parityVal = 0;

        for (int j = 1; j <= totalLen; ++j) {
            if (j & parityPos) {
                parityVal ^= receivedCode[j];
            }
        }

        if (parityVal != 0) {
            errorPos += parityPos;
        }
    }

    if (errorPos == 0) {
        cout << "\nStatus: No error detected in transmission.\n";
    } else {
        cout << "\nStatus: Error detected at bit position: " << errorPos << "\n";
        receivedCode[errorPos] ^= 1; // Flip the corrupted bit to fix it
        cout << "Corrected Code: ";
        for (int i = 1; i <= totalLen; ++i) {
            cout << receivedCode[i] << " ";
        }
        cout << "\n";
    }
}

int main() {
    // Original 4-bit data stream
    vector<int> data;
    for(int i = 0; i < 4; ++i) {
        int bit;
        cout<< "Enter bit " << i + 1 << ": ";
        cin >> bit;
        data.push_back(bit);
    }

    cout << "Original Data: ";
    for (int bit : data) cout << bit << " ";
    cout << "\n";

    // Step 1: Encoding
    vector<int> encoded = generateHammingCode(data);
    int r = calculateParityBits(data.size());

    cout << "Encoded Hamming Code: ";
    for (size_t i = 1; i < encoded.size(); ++i) {
        cout << encoded[i] << " ";
    }
    cout << "\n";

    // Step 2: Simulating transmission with a flipped bit (position 5)
    vector<int> received = encoded;
    int errorBit = 5;
    received[errorBit] ^= 1; // Flip bit

    cout << "\nReceived Code (with error at pos " << errorBit << "): ";
    for (size_t i = 1; i < received.size(); ++i) {
        cout << received[i] << " ";
    }
    cout << "\n";

    // Step 3: Error Detection & Correction
    detectAndCorrect(received, r);

    return 0;
}