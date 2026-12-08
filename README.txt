FINDIT - JAVA FILE HANDLING PROJECT
===================================

REQUIREMENTS
- Java JDK 17 or later

HOW TO RUN
1. Extract the FindIt_Java folder.
2. Open a terminal inside the FindIt_Java folder.
3. Compile:
   javac Main.java Item.java Claim.java FileHandler.java FindItService.java
4. Run:
   java Main

DATA STORAGE
The program automatically creates a data folder with:
- lost_items.txt
- found_items.txt
- claims.txt

FEATURES
- Report lost items
- Report found items
- View all items
- Search by name, category, description or location
- Find possible matches
- Submit claim requests
- View saved claims

FILE HANDLING CONCEPTS
- File and createNewFile()
- FileWriter with append mode
- BufferedWriter
- FileReader
- BufferedReader
- try-with-resources
- Exception handling

NOTE
This is a console-based working prototype. It stores data in local text files.
The matching feature suggests possible matches; it does not verify ownership.
Contact details are stored in local text files, so use sample details for demonstrations.
