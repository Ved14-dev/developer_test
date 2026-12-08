#include <iostream>
#include <string>

using namespace std;

string xorOp(string a, string b) {
	string result = "";
	for (size_t i = 1; i < b.length(); i++) {
		result += (a[i] == b[i]) ? '0' : '1';
	}
	return result;
}

string Div(string dividend, string divisor) {
	int pick = divisor.length();
	string tmp = dividend.substr(0, pick);
	int n = dividend.length();

	while (pick < n) {
		if (tmp[0] == '1') {
			tmp = xorOp(divisor, tmp) + dividend[pick];
		} else {
			string zeroStr(pick, '0');
			tmp = xorOp(zeroStr, tmp) + dividend[pick];
		}
		pick++;
	}

	if (tmp[0] == '1') {
		tmp = xorOp(divisor, tmp);
	} else {
		string zeroStr(pick, '0');
		tmp = xorOp(zeroStr, tmp);
	}

	return tmp;
}

int main() {
	string data, gp, receivedData;

	cout << "Enter Data: ";
	cin >> data;
	cout << "Enter Generator Polynomial: ";
	cin >> gp;

	string appendedData = data + string(gp.length() - 1, '0');
	string crcBits = Div(appendedData, gp);
	string codeword = data + crcBits;

	cout << "\nRemainder: " << crcBits << endl;
	cout << "Data to send (Data + CRC): " << codeword << endl;

	cout << endl;
	cout << "Enter Received Data string: ";
	cin >> receivedData;

	string remainder = Div(receivedData, gp);

	bool error = false;
	for (char c : remainder) {
		if (c == '1') {
			error = true;
			break;
		}
	}

	if (!error) {
		cout << "No error detected in transmission (Remainder: " << remainder << ")." << endl;
	} else {
		cout << "Error: (Remainder: " << remainder << ")" << endl;
	}

	return 0;
}
