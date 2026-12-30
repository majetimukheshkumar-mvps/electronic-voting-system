import java.util.*;

public class ElectronicVotingSystem {
    record Voter(String id, String name) {}

    static class Election {
        private final Map<String, Voter> voters = new HashMap<>();
        private final Map<Integer, String> candidates = new LinkedHashMap<>();
        private final Set<String> voted = new HashSet<>();
        private final List<Integer> ballots = new ArrayList<>(); // no voter ID stored

        boolean addCandidate(int no, String name) {
            return candidates.putIfAbsent(no, name) == null;
        }

        boolean register(String id, String name) {
            return voters.putIfAbsent(id, new Voter(id, name)) == null;
        }

        String vote(String id, int no) {
            if (!voters.containsKey(id)) return "Rejected: voter not registered";
            if (voted.contains(id)) return "Rejected: voter has already voted";
            if (!candidates.containsKey(no)) return "Rejected: invalid candidate";
            voted.add(id);
            ballots.add(no);
            Collections.shuffle(ballots);
            return "Vote recorded";
        }

        void printCandidates() {
            candidates.forEach((no, name) -> System.out.println("  " + no + ". " + name));
        }

        void printResults() {
            Map<Integer, Integer> tally = new HashMap<>();
            for (int no : ballots) tally.merge(no, 1, Integer::sum);
            List<Integer> order = new ArrayList<>(candidates.keySet());
            order.sort(Comparator.comparingInt((Integer no) -> tally.getOrDefault(no, 0)).reversed());
            for (int no : order)
                System.out.println("  " + candidates.get(no) + " : " + tally.getOrDefault(no, 0));
            System.out.println("Votes cast: " + ballots.size() + " of " + voters.size());
            if (ballots.isEmpty()) { System.out.println("No winner: no votes cast"); return; }
            int top = tally.getOrDefault(order.get(0), 0);
            List<String> winners = new ArrayList<>();
            for (int no : order)
                if (tally.getOrDefault(no, 0) == top) winners.add(candidates.get(no));
            System.out.println((winners.size() == 1 ? "Winner: " : "Tie between: ")
                    + String.join(", ", winners));
        }
    }

    public static void main(String[] args) {
        Election e = new Election();
        e.addCandidate(1, "Asha");
        e.addCandidate(2, "Ravi");
        e.addCandidate(3, "Meena");
        Scanner in = new Scanner(System.in);
        while (true) {
            System.out.println("\n1.Register  2.Vote  3.Results  4.Exit");
            String choice = ask(in, "Choice: ");
            switch (choice) {
                case "1" -> {
                    String id = ask(in, "Voter ID: ");
                    String name = ask(in, "Name: ");
                    System.out.println(e.register(id, name) ? "Registered" : "Rejected: duplicate voter ID");
                }
                case "2" -> {
                    String id = ask(in, "Voter ID: ");
                    e.printCandidates();
                    try {
                        System.out.println(e.vote(id, Integer.parseInt(ask(in, "Candidate number: "))));
                    } catch (NumberFormatException ex) {
                        System.out.println("Rejected: enter a number");
                    }
                }
                case "3" -> e.printResults();
                case "4" -> { return; }
                default -> System.out.println("Invalid choice");
            }
        }
    }

    static String ask(Scanner in, String prompt) {
        System.out.print(prompt);
        String s = in.hasNextLine() ? in.nextLine().trim() : "4";
        System.out.println(s); // echo so piped test runs are readable
        return s;
    }
}
