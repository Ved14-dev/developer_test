#include <iostream>
#include <string>
#include <string_view>
#include <vector>
#include <algorithm>

struct SignalLevels {
    std::string pos;
    std::string zero;
    std::string neg;
};

void renderHeader(std::string_view data) {
    std::cout << "      |";
    for (char bit : data) {
        std::cout << " " << bit << "  |";
    }
    std::cout << "\n";
}

void printGrid(std::string_view title, std::string_view data, const std::vector<SignalLevels>& levels) {
    std::cout << "\n--- " << title << " ---\n";
    renderHeader(data);

    std::cout << "+V   |";
    for (const auto& level : levels) {
        std::cout << level.pos << "|";
    }
    std::cout << "\n";

    std::cout << "0V   |";
    for (const auto& level : levels) {
        std::cout << level.zero << "|";
    }
    std::cout << "\n";

    std::cout << "-V   |";
    for (const auto& level : levels) {
        std::cout << level.neg << "|";
    }
    std::cout << "\n\n";
}

void unipolarNRZ(std::string_view data) {
    std::vector<SignalLevels> levels;
    for (char bit : data) {
        if (bit == '1') {
            levels.push_back({"____", "    ", "    "});
        } else {
            levels.push_back({"    ", "____", "    "});
        }
    }
    printGrid("Unipolar NRZ", data, levels);
}

void polarNRZL(std::string_view data) {
    std::vector<SignalLevels> levels;
    for (char bit : data) {
        if (bit == '0') {
            levels.push_back({"____", "    ", "    "});
        } else {
            levels.push_back({"    ", "    ", "____"});
        }
    }
    printGrid("Polar NRZ-L", data, levels);
}

void polarNRZI(std::string_view data) {
    std::vector<SignalLevels> levels;
    char currentSignal = '1';

    for (char bit : data) {
        if (bit == '1') {
            currentSignal = (currentSignal == '1') ? '0' : '1';
        }
        if (currentSignal == '1') {
            levels.push_back({"____", "    ", "    "});
        } else {
            levels.push_back({"    ", "    ", "____"});
        }
    }
    printGrid("Polar NRZ-I", data, levels);
}

void bipolarAMI(std::string_view data) {
    std::vector<SignalLevels> levels;
    bool positivePulse = true;

    for (char bit : data) {
        if (bit == '0') {
            levels.push_back({"    ", "____", "    "});
        } else {
            if (positivePulse) {
                levels.push_back({"____", "    ", "    "});
            } else {
                levels.push_back({"    ", "    ", "____"});
            }
            positivePulse = !positivePulse;
        }
    }
    printGrid("Bipolar (AMI)", data, levels);
}

void manchester(std::string_view data) {
    std::vector<SignalLevels> levels;
    for (char bit : data) {
        if (bit == '0') {
            levels.push_back({"  __", "    ", "__  "});
        } else {
            levels.push_back({"__  ", "    ", "  __"});
        }
    }
    printGrid("Manchester", data, levels);
}

void diffManchester(std::string_view data) {
    std::vector<SignalLevels> levels;
    bool currentHigh = false;

    for (char bit : data) {
        if (bit == '0') {
            currentHigh = !currentHigh;
        }
        if (currentHigh) {
            levels.push_back({"__  ", "    ", "  __"});
        } else {
            levels.push_back({"  __", "    ", "__  "});
        }
        currentHigh = !currentHigh;
    }
    printGrid("Differential Manchester", data, levels);
}

bool isValidBinary(std::string_view str) {
    return !str.empty() && std::all_of(str.begin(), str.end(), [](char c) {
        return c == '0' || c == '1';
    });
}

int main() {
    int choice;
    std::string data;

    do {
        std::cout << "    LINE CODING   \n";
        std::cout << "1. Unipolar NRZ\n";
        std::cout << "2. Polar NRZ-L\n";
        std::cout << "3. Polar NRZ-I\n";
        std::cout << "4. Bipolar (AMI)\n";
        std::cout << "5. Manchester\n";
        std::cout << "6. Differential Manchester\n";
        std::cout << "7. Exit\n";
        std::cout << "Enter choice: ";
        std::cin >> choice;

        if (choice >= 1 && choice <= 6) {
            std::cout << "Enter data: ";
            std::cin >> data;

            if (!isValidBinary(data)) {
                std::cout << "Error: Input must contain only 0s and 1s.\n\n";
                continue;
            }
        }

        switch (choice) {
            case 1: unipolarNRZ(data); break;
            case 2: polarNRZL(data); break;
            case 3: polarNRZI(data); break;
            case 4: bipolarAMI(data); break;
            case 5: manchester(data); break;
            case 6: diffManchester(data); break;
            case 7: std::cout << "Exiting...\n"; break;
            default: std::cout << "Invalid choice!\n\n";
        }

    } while (choice != 7);

    return 0;
}
