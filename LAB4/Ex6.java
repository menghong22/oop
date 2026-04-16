package LAB4;

// 1. Student Class acting as a Node
class Student {
    String name, id, gender, major, phone; // 5 attributes
    Student next; // Pointer to the next student

    public Student(String name) {
        this.name = name;
        this.next = null;
    }
}

// 2. StudentList Class (Custom Linked List)
class StudentList {
    private Student head;

    // add: to add to last element of the list
    public void add(String name) {
        Student newStudent = new Student(name);
        if (head == null) {
            head = newStudent;
        } else {
            Student temp = head;
            while (temp.next != null) {
                temp = temp.next;
            }
            temp.next = newStudent;
        }
    }

    // remove: to remove at a specific index
    public void remove(int index) {
        if (head == null) {
            System.out.println("Array is empty");
            return;
        }
        if (index == 0) {
            head = head.next;
            return;
        }
        
        Student temp = head;
        int count = 0;
        while (temp != null && count < index - 1) {
            temp = temp.next;
            count++;
        }

        if (temp == null || temp.next == null) {
            System.out.println("Index is out of range");
        } else {
            temp.next = temp.next.next;
        }
    }

    // removeLast: to remove last element from the list
    public void removeLast() {
        if (head == null) return;
        if (head.next == null) {
            head = null;
            return;
        }
        Student temp = head;
        while (temp.next.next != null) {
            temp = temp.next;
        }
        temp.next = null;
    }

    // clear: to clear all elements from the list
    public void clear() {
        head = null;
    }

    // display: to match usage example
    public void display() {
        if (head == null) {
            System.out.println("Array is empty");
            return;
        }
        Student temp = head;
        while (temp != null) {
            System.out.print(temp.name + " ");
            temp = temp.next;
        }
        System.out.println();
    }
}

// 3. Main Class (Matches your Usage Example image)
public class Ex6 {
    public static void main(String[] args) {
        StudentList myArr = new StudentList();

        System.out.println("==> Add");
        myArr.add("Makara");
        myArr.add("Kompheak");
        myArr.display();

        System.out.println("\n==> Remove at last");
        myArr.removeLast();
        myArr.add("Minea");
        myArr.add("Mehsa");
        myArr.display();

        System.out.println("\n==> Remove at larger index");
        myArr.remove(10);

        System.out.println("==> Clear all element");
        myArr.clear();
        myArr.display();
    }
}