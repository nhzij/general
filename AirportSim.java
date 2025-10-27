package AirPortSim;

import java.io.File;
import java.io.FileNotFoundException;
import java.util.LinkedList;
import java.util.Queue;
import java.util.Scanner;

public class AirportSim {
	
	private static int takeoff_duration;
	private static int landing_duration;
	private static double departure_rate;
	private static double arrival_rate;
	private static int reserve_fuel_time;
	private static int simulation_time;
	private static String description;
	
	public static void main(String[] args) throws FileNotFoundException {
		File file = new File("busier.data");
		Scanner sc = new Scanner(file);
		takeoff_duration = sc.nextInt();
		landing_duration = sc.nextInt();
		departure_rate = sc.nextDouble();
		arrival_rate = sc.nextDouble();
		reserve_fuel_time = sc.nextInt();
		simulation_time = sc.nextInt();
		sc.nextLine();
		String description = sc.nextLine();
		System.out.println("Description: " + description);
		
		//Single-Runway Simulation
		System.out.println();
		int currentTime = 0;
		
		Queue<Plane> departure_queue = new LinkedList<Plane>();
		Queue<Plane> arrival_queue = new LinkedList<Plane>();
		boolean runway_occupied = false;
		int planes_departed = 0;
		int planes_landed = 0;
		int planes_crashed = 0;
		Plane planeOnRunway = new Plane();
		int totalDepartWait = 0;
		int totalArriveWait = 0;
		
		while(currentTime <= simulation_time) {
			//will a plane wish to depart?
			if(Math.random() < departure_rate) {
				departure_queue.add(new Plane(currentTime, true));
			}
			//Will a plane wish to arrive?
			if(Math.random() < arrival_rate) {
				arrival_queue.add(new Plane(currentTime, false, reserve_fuel_time));
			}
			//Is there currently a plane trying to depart? If there is, check to see if it left at the end of last minute.
			if(runway_occupied && planeOnRunway.isDeparting()) {
				if(currentTime - planeOnRunway.out >= takeoff_duration) {
					runway_occupied = false;
				}
			}
			//Is there currently a plane trying to arrive? If yes, check to see if it arrived at the end of the last minute.
			if(runway_occupied && !planeOnRunway.isDeparting()) {
				if(currentTime - planeOnRunway.out >= landing_duration) {
					runway_occupied = false;
				}
			}
			//let's see how many planes crashed in the last minute.
			while((!arrival_queue.isEmpty()) && arrival_queue.peek().fuel < currentTime - arrival_queue.peek().in) {
				planes_crashed++;
				arrival_queue.remove();
			}
			//OK, let's see if we can start landing somebody
			if((!runway_occupied) && (!arrival_queue.isEmpty())) {
				planeOnRunway = arrival_queue.remove();
				runway_occupied = true;
				planeOnRunway.out = currentTime;
				planes_landed++;
				totalArriveWait += (planeOnRunway.out - planeOnRunway.in);
			}
			//now check to see if somebody can leave
			if((!runway_occupied) && (!departure_queue.isEmpty())) {
				planeOnRunway = departure_queue.remove();
				runway_occupied = true;
				planeOnRunway.out = currentTime;
				planes_departed++;
				totalDepartWait += (planeOnRunway.out - planeOnRunway.in);
			}

			
			currentTime++;
		}
		//Print the results from the one-runway simulation
		System.out.println("One Runway Simulation Results: ");
		System.out.println("Departed Planes: " + planes_departed);
		System.out.println("Average Wait time for a Departing Plane: " + (double) totalDepartWait / planes_departed + " minutes");
		System.out.println("Landed Planes: " + planes_landed);
		System.out.println("Average Wait time for an Arriving Plane: " + (double) totalArriveWait / planes_landed + " minutes");
		System.out.println("Planes crashed: " + planes_crashed);
		
		//Oh, boy, now let's do the 2-runway simulation. A lot of this will be copy and paste.
		
		System.out.println();
		
		//reset our variables
		runway_occupied = false;
		planes_departed = 0;
		planes_landed = 0;
		planes_crashed = 0;
		totalDepartWait = 0;
		totalArriveWait = 0;
		departure_queue.clear();
		arrival_queue.clear();
		currentTime = 0;
		Plane planeOnRunwayOne = null;
		Plane planeOnRunwayTwo = null;
		
		while(currentTime <= simulation_time) {
			//will a plane wish to depart?
			if(Math.random() < departure_rate) {
				departure_queue.add(new Plane(currentTime, true));
			}
			//Will a plane wish to arrive?
			if(Math.random() < arrival_rate) {
				arrival_queue.add(new Plane(currentTime, false, reserve_fuel_time));
			}
			//Is there currently a plane trying to depart? If there is, check to see if either of the planes in it left at the end of last minute.
			if(runway_occupied && (planeOnRunwayOne.isDeparting() || planeOnRunwayTwo.isDeparting())) {
				if(planeOnRunwayOne.isDeparting() && currentTime - planeOnRunwayOne.out >= takeoff_duration) {
					runway_occupied = false;
					planeOnRunwayOne = null;
				}
				if(planeOnRunwayTwo.isDeparting() && currentTime - planeOnRunwayTwo.out >= takeoff_duration) {
					runway_occupied = false;
					planeOnRunwayTwo = null;
				}
			}
			//Same thing but for arrival
			if(runway_occupied && ((!planeOnRunwayOne.isDeparting()) || !(planeOnRunwayTwo.isDeparting()))) {
				if((!planeOnRunwayOne.isDeparting()) && currentTime - planeOnRunwayOne.out >= landing_duration) {
					runway_occupied = false;
					planeOnRunwayOne = null;
				}
				if((!planeOnRunwayTwo.isDeparting()) && currentTime - planeOnRunwayTwo.out >= landing_duration) {
					runway_occupied = false;
					planeOnRunwayTwo = null;
				}
			}
			//Let's see how many planes crashed last minute
			while((!arrival_queue.isEmpty()) && arrival_queue.peek().fuel < currentTime - arrival_queue.peek().in) {
				planes_crashed++;
				arrival_queue.remove();
			}
			//Now let's try to land somebody
			if((!runway_occupied) && (!arrival_queue.isEmpty())) {
				if(planeOnRunwayOne == null) {
					planeOnRunwayOne = arrival_queue.remove();
					planeOnRunwayOne.out = currentTime;
					planes_landed++;
					totalArriveWait += (planeOnRunwayOne.out - planeOnRunwayOne.in);
				}
				if(planeOnRunwayTwo == null && (!arrival_queue.isEmpty())) {
					planeOnRunwayTwo = arrival_queue.remove();
					planeOnRunwayTwo.out = currentTime;
					planes_landed++;
					totalArriveWait += (planeOnRunwayTwo.out - planeOnRunwayTwo.in);
				}
				if(planeOnRunwayOne != null && planeOnRunwayTwo != null) {
					runway_occupied = true;
				}
			}
			//now let's try to depart
			if((!runway_occupied) && (!departure_queue.isEmpty())) {
				if(planeOnRunwayOne == null) {
					planeOnRunwayOne = departure_queue.remove();
					planeOnRunwayOne.out = currentTime;
					planes_departed++;
					totalDepartWait += (planeOnRunwayOne.out - planeOnRunwayOne.in);
				}
				if(planeOnRunwayTwo == null && (!departure_queue.isEmpty())) {
					planeOnRunwayTwo = departure_queue.remove();
					planeOnRunwayTwo.out = currentTime;
					planes_departed++;
					totalDepartWait += (planeOnRunwayTwo.out - planeOnRunwayTwo.in);
				}
				if(planeOnRunwayOne != null && planeOnRunwayTwo != null) {
					runway_occupied = true;
				}
			}
			
			currentTime++;
		}
		
	
	//Print the results from the two-runway simulation
		System.out.println("Two Runway Simulation Results: ");
		System.out.println("Departed Planes: " + planes_departed);
		System.out.println("Average Wait time for a Departing Plane: " + (double) totalDepartWait / planes_departed + " minutes");
		System.out.println("Landed Planes: " + planes_landed);
		System.out.println("Average Wait time for an Arriving Plane: " + (double) totalArriveWait / planes_landed + " minutes");
		System.out.println("Planes crashed: " + planes_crashed);
		
		//Run the single runway simulation but with the 1/3 chance of the departing plane getting to go.
		//reset our variables
		runway_occupied = false;
		planes_departed = 0;
		planes_landed = 0;
		planes_crashed = 0;
		totalDepartWait = 0;
		totalArriveWait = 0;
		departure_queue.clear();
		arrival_queue.clear();
		currentTime = 0;
		
		while(currentTime <= simulation_time) {
			//will a plane wish to depart?
			if(Math.random() < departure_rate) {
				departure_queue.add(new Plane(currentTime, true));
			}
			//Will a plane wish to arrive?
			if(Math.random() < arrival_rate) {
				arrival_queue.add(new Plane(currentTime, false, reserve_fuel_time));
			}
			//Is there currently a plane trying to depart? If there is, check to see if it left at the end of last minute.
			if(runway_occupied && planeOnRunway.isDeparting()) {
				if(currentTime - planeOnRunway.out >= takeoff_duration) {
					runway_occupied = false;
				}
			}
			//Is there currently a plane trying to arrive? If yes, check to see if it arrived at the end of the last minute.
			if(runway_occupied && !planeOnRunway.isDeparting()) {
				if(currentTime - planeOnRunway.out >= landing_duration) {
					runway_occupied = false;
				}
			}
			//let's see how many planes crashed in the last minute.
			while((!arrival_queue.isEmpty()) && arrival_queue.peek().fuel < currentTime - arrival_queue.peek().in) {
				planes_crashed++;
				arrival_queue.remove();
			}
			//OK, let's see if we can start landing somebody IF THE NUMBER IS LESS THAN 0.667
			double rand = Math.random();
			if(rand <= 0.6666667) {
				if((!runway_occupied) && (!arrival_queue.isEmpty())) {
					planeOnRunway = arrival_queue.remove();
					runway_occupied = true;
					planeOnRunway.out = currentTime;
					planes_landed++;
					totalArriveWait += (planeOnRunway.out - planeOnRunway.in);
				}
			}
			//now check to see if somebody can leave
			if((!runway_occupied) && (!departure_queue.isEmpty())) {
				planeOnRunway = departure_queue.remove();
				runway_occupied = true;
				planeOnRunway.out = currentTime;
				planes_departed++;
				totalDepartWait += (planeOnRunway.out - planeOnRunway.in);
			}
			//now check to arrive if rand was the other way
			if((!runway_occupied) && (!arrival_queue.isEmpty())) {
				planeOnRunway = arrival_queue.remove();
				runway_occupied = true;
				planeOnRunway.out = currentTime;
				planes_landed++;
				totalArriveWait += (planeOnRunway.out - planeOnRunway.in);
			}

			
			currentTime++;
		}
		//Print the results from the one-runway simulation
		System.out.println();
		System.out.println("One Runway Simulation Results with a 1/3 Chance of Departure: ");
		System.out.println("Departed Planes: " + planes_departed);
		System.out.println("Average Wait time for a Departing Plane: " + (double) totalDepartWait / planes_departed + " minutes");
		System.out.println("Landed Planes: " + planes_landed);
		System.out.println("Average Wait time for an Arriving Plane: " + (double) totalArriveWait / planes_landed + " minutes");
		System.out.println("Planes crashed: " + planes_crashed);
		
		//Almost there...same but for 2 runways.
		//reset our variables
		runway_occupied = false;
		planes_departed = 0;
		planes_landed = 0;
		planes_crashed = 0;
		totalDepartWait = 0;
		totalArriveWait = 0;
		departure_queue.clear();
		arrival_queue.clear();
		currentTime = 0;
		planeOnRunwayOne = null;
		planeOnRunwayTwo = null;
		
		while(currentTime <= simulation_time) {
			//will a plane wish to depart?
			if(Math.random() < departure_rate) {
				departure_queue.add(new Plane(currentTime, true));
			}
			//Will a plane wish to arrive?
			if(Math.random() < arrival_rate) {
				arrival_queue.add(new Plane(currentTime, false, reserve_fuel_time));
			}
			//Is there currently a plane trying to depart? If there is, check to see if either of the planes in it left at the end of last minute.
			if(runway_occupied && (planeOnRunwayOne.isDeparting() || planeOnRunwayTwo.isDeparting())) {
				if(planeOnRunwayOne.isDeparting() && currentTime - planeOnRunwayOne.out >= takeoff_duration) {
					runway_occupied = false;
					planeOnRunwayOne = null;
				}
				if(planeOnRunwayTwo.isDeparting() && currentTime - planeOnRunwayTwo.out >= takeoff_duration) {
					runway_occupied = false;
					planeOnRunwayTwo = null;
				}
			}
			//Same thing but for arrival
			if(runway_occupied && ((!planeOnRunwayOne.isDeparting()) || !(planeOnRunwayTwo.isDeparting()))) {
				if((!planeOnRunwayOne.isDeparting()) && currentTime - planeOnRunwayOne.out >= landing_duration) {
					runway_occupied = false;
					planeOnRunwayOne = null;
				}
				if((!planeOnRunwayTwo.isDeparting()) && currentTime - planeOnRunwayTwo.out >= landing_duration) {
					runway_occupied = false;
					planeOnRunwayTwo = null;
				}
			}
			//Let's see how many planes crashed last minute
			while((!arrival_queue.isEmpty()) && arrival_queue.peek().fuel < currentTime - arrival_queue.peek().in) {
				planes_crashed++;
				arrival_queue.remove();
			}
			//Now let's try to land somebody IF WE HAVE THE RANDOM NUMBER
			double rand = Math.random();
			if(rand <= 0.666667) {
				if((!runway_occupied) && (!arrival_queue.isEmpty())) {
					if(planeOnRunwayOne == null) {
						planeOnRunwayOne = arrival_queue.remove();
						planeOnRunwayOne.out = currentTime;
						planes_landed++;
						totalArriveWait += (planeOnRunwayOne.out - planeOnRunwayOne.in);
					}
					if(planeOnRunwayTwo == null && (!arrival_queue.isEmpty())) {
						planeOnRunwayTwo = arrival_queue.remove();
						planeOnRunwayTwo.out = currentTime;
						planes_landed++;
						totalArriveWait += (planeOnRunwayTwo.out - planeOnRunwayTwo.in);
					}
					if(planeOnRunwayOne != null && planeOnRunwayTwo != null) {
						runway_occupied = true;
					}
				}
			}
			//now let's try to depart
			if((!runway_occupied) && (!departure_queue.isEmpty())) {
				if(planeOnRunwayOne == null) {
					planeOnRunwayOne = departure_queue.remove();
					planeOnRunwayOne.out = currentTime;
					planes_departed++;
					totalDepartWait += (planeOnRunwayOne.out - planeOnRunwayOne.in);
				}
				if(planeOnRunwayTwo == null && (!departure_queue.isEmpty())) {
					planeOnRunwayTwo = departure_queue.remove();
					planeOnRunwayTwo.out = currentTime;
					planes_departed++;
					totalDepartWait += (planeOnRunwayTwo.out - planeOnRunwayTwo.in);
				}
				if(planeOnRunwayOne != null && planeOnRunwayTwo != null) {
					runway_occupied = true;
				}
			}
			//arrive again
			if((!runway_occupied) && (!arrival_queue.isEmpty())) {
				if(planeOnRunwayOne == null) {
					planeOnRunwayOne = arrival_queue.remove();
					planeOnRunwayOne.out = currentTime;
					planes_landed++;
					totalArriveWait += (planeOnRunwayOne.out - planeOnRunwayOne.in);
				}
				if(planeOnRunwayTwo == null && (!arrival_queue.isEmpty())) {
					planeOnRunwayTwo = arrival_queue.remove();
					planeOnRunwayTwo.out = currentTime;
					planes_landed++;
					totalArriveWait += (planeOnRunwayTwo.out - planeOnRunwayTwo.in);
				}
				if(planeOnRunwayOne != null && planeOnRunwayTwo != null) {
					runway_occupied = true;
				}
			}
			
			currentTime++;
		}
		
		//Print the results from the two-runway simulation
		System.out.println();
		System.out.println("Two Runway Simulation Results with a 1/3 Chance of Departure: ");
		System.out.println("Departed Planes: " + planes_departed);
		System.out.println("Average Wait time for a Departing Plane: " + (double) totalDepartWait / planes_departed + " minutes");
		System.out.println("Landed Planes: " + planes_landed);
		System.out.println("Average Wait time for an Arriving Plane: " + (double) totalArriveWait / planes_landed + " minutes");
		System.out.println("Planes crashed: " + planes_crashed);
	
	
	}
	
	

}
