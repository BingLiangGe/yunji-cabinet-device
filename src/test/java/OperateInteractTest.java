public class OperateInteractTest {


    public static void main(String[] args) {
        String cell = "2,3,4,5,6,7";
        String[] cells = cell.split(",");
        for (String s : cells) {
            String text = s + "=1";
            System.out.println(text);
        }
    }

}
