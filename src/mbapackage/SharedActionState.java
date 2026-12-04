package mbapackage;

import java.net.*;
import java.io.*;

public class SharedActionState {

    private SharedActionState mySharedObj;
    private String myThreadName;
    private double mySharedVariable;
    private boolean accessing = false; // true a thread has a lock, false otherwise
    private int threadsWaiting = 0; // number of waiting writers

    // Constructor	

    private double balanceA;
    private double balanceB;
    private double balanceC;

    SharedActionState(double SharedVariable) {
        balanceA = SharedVariable;
        balanceB = SharedVariable;
        balanceC = SharedVariable;
    }

    //Attempt to aquire a lock

    public synchronized void acquireLock() throws InterruptedException {
        Thread me = Thread.currentThread(); // get a ref to the current thread
        System.out.println(me.getName() + " is attempting to acquire a lock!");
        ++threadsWaiting;
        while (accessing) { // while someone else is accessing or threadsWaiting > 0
            System.out.println(me.getName() + " waiting to get a lock as someone else is accessing...");
            //wait for the lock to be released - see releaseLock() below
            wait();
        }
        // nobody has got a lock so get one
        --threadsWaiting;
        accessing = true;
        System.out.println(me.getName() + " got a lock!");
    }

    // Releases a lock to when a thread is finished

    public synchronized void releaseLock() {
        //release the lock and tell everyone
        accessing = false;
        notifyAll();
        Thread me = Thread.currentThread(); // get a ref to the current thread
        System.out.println(me.getName() + " released a lock!");
    }

    /* The processInput method */
    public synchronized String processInput(String myThreadName, String theInput) {
        System.out.println(myThreadName + " received " + theInput);

        String theOutput = myThreadName + " received incorrect request - only understand " + "\"ADD account amount\", \"SUBTRACT account amount\", " + "or \"TRANSFER fromAccount toAccount amount\"";
        String[] parts = theInput.trim().split("\\s+");

        if (parts.length == 3 && (parts[0].equalsIgnoreCase("ADD") || parts[0].equalsIgnoreCase("SUBTRACT"))) {
            try {
                String account = parts[1];
                double value = Double.parseDouble(parts[2]);

                if (Double.isFinite(value) && value > 0) {
                    double change = value;
                    String action = "Add";

                    if (parts[0].equalsIgnoreCase("SUBTRACT")) {
                        change = -value;
                        action = "Subtract";
                    }

                    if (account.equalsIgnoreCase("A")) {
                        balanceA = balanceA + change;
                        theOutput = action + " completed. Account A balance = " + balanceA;
                    } else if (account.equalsIgnoreCase("B")) {
                        balanceB = balanceB + change;
                        theOutput = action + " completed. Account B balance = " + balanceB;
                    } else if (account.equalsIgnoreCase("C")) {
                        balanceC = balanceC + change;
                        theOutput = action + " completed. Account C balance = " + balanceC;
                    }
                }
            } catch (NumberFormatException e) {
            }
        } else if (parts.length == 4 && parts[0].equalsIgnoreCase("TRANSFER")) {
            try {
                String from = parts[1];
                String to = parts[2];
                double value = Double.parseDouble(parts[3]);

                boolean validFrom = from.equalsIgnoreCase("A") || from.equalsIgnoreCase("B")
                        || from.equalsIgnoreCase("C");
                boolean validTo = to.equalsIgnoreCase("A") || to.equalsIgnoreCase("B") || to.equalsIgnoreCase("C");

                if (validFrom && validTo && !from.equalsIgnoreCase(to) && Double.isFinite(value) && value > 0) {
                    double fromBalance;
                    double toBalance;

                    if (from.equalsIgnoreCase("A")) {
                        balanceA = balanceA - value;
                        fromBalance = balanceA;
                    } else if (from.equalsIgnoreCase("B")) {
                        balanceB = balanceB - value;
                        fromBalance = balanceB;
                    } else {
                        balanceC = balanceC - value;
                        fromBalance = balanceC;
                    }

                    if (to.equalsIgnoreCase("A")) {
                        balanceA = balanceA + value;
                        toBalance = balanceA;
                    } else if (to.equalsIgnoreCase("B")) {
                        balanceB = balanceB + value;
                        toBalance = balanceB;
                    } else {
                        balanceC = balanceC + value;
                        toBalance = balanceC;
                    }

                    theOutput = "Transfer completed. Account " + from + " balance = " + fromBalance + ", account " + to + " balance = " + toBalance;
                }
            } catch (NumberFormatException e) {
            }
        }

        System.out.println(theOutput);
        return theOutput;
    }
}
