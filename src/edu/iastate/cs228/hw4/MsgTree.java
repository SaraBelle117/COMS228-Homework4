package edu.iastate.cs228.hw4;
import java.util.Scanner;
import java.io.File;
import java.io.FileNotFoundException;

/**
 * 
 * @author Sara Theriault
 * 		   Homework 4
 * 		   Com S 228 
 * 	       Spring 2024
 * 
 * 	Archived Message Reconstruction
 *	Extra credit -- Printing statistics at end of file (not non-recursive solution)
 */

public class MsgTree {
	/**
	 * Optional use for recursive solution
	 */
	private static int staticCharIdx = 0;
	/*
	 * char that the node in the tree represents
	 */
	public char payloadChar;
	
	/*
	 * A '0' in encoded msg, left subtree
	 */
	public MsgTree left;
	
	/*
	 * A '1' in encoded msg, right subtree
	 */
	public MsgTree right;
	
	/**
	 * decoded message (String)
	 */
	private static String decodedMsg = "";
	
	/**
	 * encodingString given by first line of file
	 */
	private static String encodingString;
	
	/**
	 * format of tree (binary)
	 */
	private static String format = "";

	
	/**
	 * Constructor for building a tree from a string (recursive)
	 * @param encodingString
	 */
	public MsgTree(String encodingString) {
		this.payloadChar = encodingString.charAt(staticCharIdx);
		//move to the next index
		staticCharIdx++;
		//populates tree from left node and on
		this.left = new MsgTree(encodingString.charAt(staticCharIdx));
		if(this.left.payloadChar == '^')this.left = new MsgTree(encodingString);
		//move to the next index
		staticCharIdx++;
		//populates tree from right node and on 
		this.right = new MsgTree(encodingString.charAt(staticCharIdx));
		if(this.right.payloadChar == '^') this.right = new MsgTree(encodingString);		
	}
	
	/**
	 * Constructor for a single node w/ null children
	 * @param payloadChar
	 */
	public MsgTree(char payloadChar) {
		this.payloadChar = payloadChar;
	}
	
	/**
	 * Main method for prompting the user to enter a filename.
	 * This method also makes sure the file type is .arch. 
	 * 
	 * Absolute path for text files: 
	 * /Users/saratheriault/codelol/ComS228_homework4/src/edu/iastate/cs228/hw4/cadbard.arch
	 * /Users/saratheriault/codelol/ComS228_homework4/src/edu/iastate/cs228/hw4/constitution.arch
	 * /Users/saratheriault/codelol/ComS228_homework4/src/edu/iastate/cs228/hw4/monalisa.arch
	 * /Users/saratheriault/codelol/ComS228_homework4/src/edu/iastate/cs228/hw4/twocities.arch
	 *
	 * @param args
	 * @throws FileNotFoundException 
	 */
	public static void main(String[] args) throws FileNotFoundException {
		Scanner scnr = new Scanner(System.in);
		System.out.println("Please enter filename to decode:");
		String fileName = scnr.next();
		scnr.close();
		//make sure file ends with .arch (substring should always be .arch) 
		String checkArchFile = fileName.substring(fileName.length()-5, fileName.length());
		if(checkArchFile.compareTo(".arch")== 0){
			parseFileForEncodingString(fileName);
			MsgTree tree = new MsgTree(encodingString);
			
			System.out.println("Character     code\n-------------------------");
			printCodes(tree, "");
			tree.decode(tree, format);
			System.out.println("\nMESSAGE:\n" + decodedMsg);
			tree.printStatistics();
		}
		else {
			throw new FileNotFoundException("File must end with .arch.");
		}
		
		
	}
	
	/**
	 * Method to print characters & their binary codes
	 * (recursive)
	 * @param root
	 * @param code
	 */
	public static void printCodes(MsgTree root, String code) {
		//base case
		if(root == null) return;
		char c = root.payloadChar;
		//node is not a leaf, print codes of children
		if(c == '^') {
			printCodes(root.left, code + "0");
			printCodes(root.right, code + "1");
		}
		//make sure \n is printed as a char and not a new line
		else if(c == '\n') {
			System.out.printf("    \\n  %15s\n", code);
		}
		//print the payloadChar, with the given code
		else {
			System.out.printf("%5c   %15s\n", root.payloadChar, code);
		}
		
	}
	
	/**
	 * Decodes the given message, prints the code and msg
	 * @param codes
	 * @param msg 
	 */
	public void decode(MsgTree codes, String msg) {
		//current node (start at root)
		MsgTree node = codes;
			//use msg to traverse through tree according to msg
			for(int i = 0; i < msg.length(); i++) {
				char c = msg.charAt(i);
					//go to left child if 0
					if(c == '0') node = node.left;
					//else go to right child
					if(c == '1') node = node.right;
				//if node is a leaf, add payloadChar to decoded message
				if(node.right == null || node.left == null) {
					decodedMsg += node.payloadChar;
					node = codes;
				}
			}
	}
	
	/**
	 * @author Sara Theriault
	 * Helper method for parsing file
	 * @param file name
	 * @throws file not found exception if file is not found
	 */
	private static void parseFileForEncodingString(String fileName) throws FileNotFoundException{
		File f = new File(fileName);
		Scanner scnr = new Scanner(f);		
		
		encodingString = scnr.nextLine();
		//read second line (may be part of format or encodingString)
		String secondLine = scnr.nextLine();
		if(secondLine.charAt(0) != '1' && secondLine.charAt(0) != '0') {
			//second line is still part of encoding string
			encodingString += '\n';
			encodingString += secondLine;
		}
		else {
			//if not part of encoding string, part of the binary format
			format += secondLine;
		}
		//account for a possible third line (which will never be part of encodingString)
		if(scnr.hasNext())format += scnr.next();
		scnr.close();
	
	}
	
	/**
	 * @author Sara Theriault
	 * Prints statistics of the method (Extra credit):
	 * Average bits/char
	 * Total characters
	 * Space Savings (as a percentage)
	 */
	private void printStatistics() {
		System.out.println("\nSTATISTICS:");
		double avg = format.length()/(double)decodedMsg.length();
		System.out.printf("Avg bits/char: %12.1f\n", avg);
		System.out.printf("Total characters: %9d\n", decodedMsg.length());
		double savings = (1 - decodedMsg.length()/(double)format.length()) *100;
		System.out.printf("Space savings: %12.1f%%\n", savings);
		
	}
	
}
