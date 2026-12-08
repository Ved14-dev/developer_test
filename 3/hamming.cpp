#include <iostream>
#include <string>

using namespace std;

int main() {
    string data;

    cout << "Enter 4-bit Binary Data: ";
    cin >> data;

    int d4 = data[0] - '0';
    int d3 = data[1] - '0';
    int d2 = data[2] - '0';
    int d1 = data[3] - '0';

    int p1 = d1 ^ d2 ^ d4;
    int p2 = d1 ^ d3 ^ d4;
    int p4 = d2 ^ d3 ^ d4;

    string codeword = "";
    codeword += to_string(d4);
    codeword += to_string(d3);
    codeword += to_string(d2);
    codeword += to_string(p4);
    codeword += to_string(d1);
    codeword += to_string(p2);
    codeword += to_string(p1);

    cout << "\nHamming Codeword: " << codeword << endl;

    string receivedData;
    cout << "Enter 7-bit Received Data: ";
    cin >> receivedData;

    if (receivedData.length() != 7) {
        cout << "Invalid input!" << endl;
        return 1;
    }

    int r1 = receivedData[6] - '0';
    int r2 = receivedData[5] - '0';
    int r3 = receivedData[4] - '0';
    int r4 = receivedData[3] - '0';
    int r5 = receivedData[2] - '0';
    int r6 = receivedData[1] - '0';
    int r7 = receivedData[0] - '0';

    int c1 = r1 ^ r3 ^ r5 ^ r7;
    int c2 = r2 ^ r3 ^ r6 ^ r7;
    int c4 = r4 ^ r5 ^ r6 ^ r7;

    int errorPos = (c4 * 4) + (c2 * 2) + (c1 * 1);

    if (errorPos == 0) {
        cout << "No error detected " << endl;
    } else {
        cout << "Error detected at Bit Position " << errorPos << endl;

        int targetIndex = 7 - errorPos;
        receivedData[targetIndex] = (receivedData[targetIndex] == '0') ? '1' : '0';

        cout << "Corrected Codeword: " << receivedData << endl;
    }

    return 0;
}
