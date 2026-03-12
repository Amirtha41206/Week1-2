import java.util.*;

class ParkingSpot {

    enum Status {
        EMPTY, OCCUPIED, DELETED
    }

    String licensePlate;
    long entryTime;
    Status status;

    ParkingSpot() {
        status = Status.EMPTY;
    }
}

class ParkingLotOpenAddressing {

    private ParkingSpot[] table;
    private int capacity = 500;
    private int size = 0;

    private int totalProbes = 0;
    private int totalParkOperations = 0;

    private int[] hourlyCount = new int[24];

    public ParkingLotOpenAddressing() {
        table = new ParkingSpot[capacity];
        for (int i = 0; i < capacity; i++)
            table[i] = new ParkingSpot();
    }

    private int hash(String plate) {
        return Math.abs(plate.hashCode()) % capacity;
    }

    public void parkVehicle(String licensePlate) {

        int index = hash(licensePlate);
        int probes = 0;

        while (table[index].status == ParkingSpot.Status.OCCUPIED) {
            index = (index + 1) % capacity;
            probes++;
        }

        table[index].licensePlate = licensePlate;
        table[index].entryTime = System.currentTimeMillis();
        table[index].status = ParkingSpot.Status.OCCUPIED;

        size++;

        totalProbes += probes;
        totalParkOperations++;

        int hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY);
        hourlyCount[hour]++;

        System.out.println("parkVehicle(\"" + licensePlate + "\") → Assigned spot #" +
                index + " (" + probes + " probes)");
    }

    public void exitVehicle(String licensePlate) {

        int index = hash(licensePlate);

        while (table[index].status != ParkingSpot.Status.EMPTY) {

            if (table[index].status == ParkingSpot.Status.OCCUPIED &&
                    table[index].licensePlate.equals(licensePlate)) {

                long exitTime = System.currentTimeMillis();

                long durationMillis = exitTime - table[index].entryTime;

                double hours = durationMillis / (1000.0 * 60 * 60);

                double fee = Math.ceil(hours) * 5.0;

                table[index].status = ParkingSpot.Status.DELETED;
                size--;

                long minutes = (long) (hours * 60);

                System.out.println("exitVehicle(\"" + licensePlate + "\") → Spot #" + index +
                        " freed, Duration: " + minutes / 60 + "h " + minutes % 60 +
                        "m, Fee: $" + fee);

                return;
            }

            index = (index + 1) % capacity;
        }

        System.out.println("Vehicle not found.");
    }

    public void getStatistics() {

        double occupancy = (size * 100.0) / capacity;

        double avgProbes = totalParkOperations == 0 ? 0 :
                (double) totalProbes / totalParkOperations;

        int peakHour = 0;
        int max = 0;

        for (int i = 0; i < 24; i++) {
            if (hourlyCount[i] > max) {
                max = hourlyCount[i];
                peakHour = i;
            }
        }

        System.out.println("Occupancy: " + String.format("%.2f", occupancy) + "%");
        System.out.println("Avg Probes: " + String.format("%.2f", avgProbes));
        System.out.println("Peak Hour: " + peakHour + "-" + (peakHour + 1) + " PM");
    }
}

public class ParkingLotDemo {

    public static void main(String[] args) throws Exception {

        ParkingLotOpenAddressing lot = new ParkingLotOpenAddressing();

        lot.parkVehicle("ABC-1234");
        lot.parkVehicle("ABC-1235");
        lot.parkVehicle("XYZ-9999");

        Thread.sleep(2000);

        lot.exitVehicle("ABC-1234");

        lot.getStatistics();
    }
}