import java.util.Scanner;

public class Main {
    private static Graph<String> graph;
    private static Scanner input = new Scanner(System.in);

    public static void main(String[] args) {
        System.out.println(Constants.GREETING);
        System.out.println(Constants.IS_DIRECTED);
        System.out.println(Constants.DIRECTED);
        System.out.println(Constants.NOT_DIRECTED);
        boolean isDirected = getValidInt(1, 2) == 1;
        graph = new Graph<>(isDirected);
        boolean flag = true;
        while (flag) {
            System.out.println(Constants.MENU);
            System.out.println(Constants.ADD_VERTEX_MENU);
            System.out.println(Constants.ADD_EDGE_MENU);
            System.out.println(Constants.REMOVE_VERTEX_MENU);
            System.out.println(Constants.REMOVE_EDGE_MENU);
            System.out.println(Constants.GET_LIST_MENU);
            System.out.println(Constants.GET_WHOLE_LIST_MENU);
            System.out.println(Constants.DFS_MENU);
            System.out.println(Constants.BFS_MENU);
            System.out.println(Constants.SEARCH_CYCLE);
            System.out.println(Constants.EXIT_MENU);

            System.out.print(Constants.CHOOSE);
            int choice = getValidInt(0, 9);
            switch (choice) {
                case 1: {
                    addVertexMenu();
                    break;
                }
                case 2: {
                    addEdgeMenu();
                    break;
                }
                case 3: {
                    removeVertexMenu();
                    break;
                }
                case 4: {
                    removeEdgeMenu();
                    break;
                }
                case 5: {
                    printListAdjacentMenu();
                    break;
                }
                case 6: {
                    graph.printWholeListAdjacent();
                    break;
                }
                case 7: {
                    dfsMenu();
                    break;
                }
                case 8: {
                    bfsMenu();
                    break;
                }
                case 9: {
                    searchCycleMenu();
                    break;
                }
                case 0: {
                    System.out.println(Constants.GOODBYE);
                    flag = false;
                }
            }
        }
        input.close();
    }

    private static void addVertexMenu() {
        System.out.println(Constants.INPUT_VERTEX);
        String v = getValidString();
        graph.addVertex(v);
    }

    private static void addEdgeMenu() {
        System.out.println(Constants.INPUT_VERTEX);
        String from = getValidString();
        System.out.println(Constants.INPUT_VERTEX);
        String to = getValidString();
        System.out.println(Constants.INPUT_WEIGHT);
        int w = getAnyInt();
        graph.addEdge(from, to, w);
    }

    private static void removeVertexMenu() {
        System.out.println(Constants.INPUT_VERTEX);
        String v = getValidString();
        graph.removeVertex(v);
    }

    private static void removeEdgeMenu() {
        System.out.println(Constants.INPUT_VERTEX);
        String from = getValidString();
        System.out.println(Constants.INPUT_VERTEX);
        String to = getValidString();
        graph.removeEdge(from, to);
    }

    private static void printListAdjacentMenu() {
        System.out.println(Constants.INPUT_VERTEX);
        String v = getValidString();
        MyList<String> listAdjacent = graph.getAdjacent(v);
        if (listAdjacent.size() == 0) {
            System.out.println(Constants.NOT_ADJACENT);
            return;
        }
        System.out.println(Constants.ADJACENT);
        for (int i = 0; i < listAdjacent.size(); ++i) {
            System.out.println(listAdjacent.get(i));
        }
    }

    private static void dfsMenu() {
        System.out.println(Constants.INPUT_VERTEX);
        String start = getValidString();
        System.out.println(Constants.DFS);
        graph.dfs(start);
    }

    private static void bfsMenu() {
        System.out.println(Constants.INPUT_VERTEX);
        String start = getValidString();
        System.out.println(Constants.BFS);
        graph.bfs(start);
    }

    private static void searchCycleMenu() {
        if (graph.isDirected()) {
            if (graph.CycleDirected()) {
                System.out.println(Constants.CYCLE_EXIST);
            } else {
                System.out.println(Constants.CYCLE_NOT_EXIST);
            }
        } else {
            if (graph.CycleUndirected()) {
                System.out.println(Constants.CYCLE_EXIST);
            } else {
                System.out.println(Constants.CYCLE_NOT_EXIST);
            }
        }
    }

    //Утилиты
    private static int getValidInt(int lowerLimit, int upperLimit) {
        while (true) {
            try {
                String gettingInput = input.nextLine().trim();
                int gettingInputInt = Integer.parseInt(gettingInput);
                if (lowerLimit <= gettingInputInt && gettingInputInt <= upperLimit) {
                    return gettingInputInt;
                }
                else {
                    System.out.println(Constants.CHOOSE_NUMBER + lowerLimit + " - " + upperLimit + " ");
                }
            }
            catch (NumberFormatException e) {
                System.out.println(Constants.INCORRECT_INFORMATION);
            }
        }
    }

    private static String getValidString() {
        while (true) {
            String text = input.nextLine().trim();
            if (!text.isEmpty()) {
                return text;
            }
            System.out.print(Constants.INCORRECT_STRING);
        }
    }

    private static int getAnyInt() {
        while(true) {
            try {
                return Integer.parseInt(input.nextLine().trim());
            } catch (NumberFormatException e) {
                System.out.println(Constants.INCORRECT_INT);
            }
        }
    }
}