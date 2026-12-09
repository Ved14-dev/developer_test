#include <iostream>
#include <string>
#include <vector>

using namespace std;

bool isPowerOfTwo(int x) {
    return (x > 0) && ((x & (x - 1)) == 0);
}

bool isValidBinary(const string& s) {
    if (s.empty()) return false;
    for (char c : s) {
        if (c != '0' && c != '1') return false;
    }
    return true;
}

int main() {
    string data;
    cout << "Enter Binary Dataword: ";
    cin >> data;

    if (!isValidBinary(data)) {
        cout << "Invalid binary input!" << endl;
        return 1;
    }

    int m = data.length(); 
    int r = 0;           

    while ((1 << r) < (m + r + 1)) {
        r++;
    }

    int n = m + r; 

 
    vector<int> codeword(n + 1, 0);

    int dataIdx = 0;
    for (int pos = n; pos >= 1; pos--) {
        if (!isPowerOfTwo(pos)) {
            codeword[pos] = data[dataIdx++] - '0';
        }
    }

    for (int i = 0; i < r; i++) {
        int pPos = (1 << i); 
        int parity = 0;

        for (int pos = 1; pos <= n; pos++) {
            if ((pos & pPos) != 0 && pos != pPos) {
                parity ^= codeword[pos];
            }
        }
        codeword[pPos] = parity;
    }

    cout << "\nNumber of Parity Bits: " << r << endl;
    cout << "Hamming Codeword (" << n << "-bit): ";
    for (int pos = n; pos >= 1; pos--) {
        cout << codeword[pos];
    }
    cout << endl;

    string receivedData;
    cout << "\nEnter " << n << "-bit Received Data: ";
    cin >> receivedData;

    if (receivedData.length() != static_cast<size_t>(n) || !isValidBinary(receivedData)) {
        cout << "Invalid input! Expected " << n << " binary digits." << endl;
        return 1;
    }

    vector<int> received(n + 1, 0);
    for (int pos = 1; pos <= n; pos++) {
        received[pos] = receivedData[n - pos] - '0';
    }

    int errorPos = 0;
    for (int i = 0; i < r; i++) {
        int pPos = (1 << i);
        int check = 0;

        for (int pos = 1; pos <= n; pos++) {
            if ((pos & pPos) != 0) {
                check ^= received[pos];
            }
        }

        if (check != 0) {
            errorPos += pPos;
        }
    }

    if (errorPos == 0) {
        cout << "No error detected." << endl;
    } else {
        cout << "Error detected at Bit Position " << errorPos << " (from right)" << endl;

        int targetIndex = n - errorPos;
        receivedData[targetIndex] = (receivedData[targetIndex] == '0') ? '1' : '0';

        cout << "Corrected Codeword: " << receivedData << endl;
    }

    return 0;
}
