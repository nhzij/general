public class UnlimitedInteger
{
	
	Digit head;
	
	protected class Digit{
		int value;
		Digit next;
	}
	
    public UnlimitedInteger() {
    	Digit temp = new Digit();
    	temp.value = 0;
    	head = temp;
    }
    
    public UnlimitedInteger(String y) {
    	for (int i = 0; i < y.length(); i++) {
    		char c = y.charAt(i);
    		int val = c - '0';
    		Digit temp = new Digit();
    		temp.value = val;
    		temp.next = head;
    		head = temp;
    	}
    }
    
    public UnlimitedInteger add(UnlimitedInteger y) {
        Digit topCursor = this.head;
        Digit bottomCursor = y.head;
        int carry = 0;
        Digit sumCursor = new Digit();
        UnlimitedInteger x = new UnlimitedInteger();
        sumCursor = x.head;
        
        while(topCursor != null || bottomCursor != null || carry > 0) {
        	int sum = (topCursor == null ? 0 : topCursor.value) + (bottomCursor == null ? 0 : bottomCursor.value) + carry;
        	Digit temp = new Digit();
        	temp.value = sum % 10;
        	carry = sum / 10;
        	sumCursor.next = temp;
        	sumCursor = sumCursor.next;
        	topCursor = topCursor == null ? null : topCursor.next;
        	bottomCursor = bottomCursor == null ? null : bottomCursor.next;
        }
        
        x.head = x.head.next;
        
        return x;
    }

    public UnlimitedInteger subtract(UnlimitedInteger y) {
    	Digit topCursor = this.head;
        Digit bottomCursor = y.head;
        Digit sumCursor = new Digit();
        UnlimitedInteger x = new UnlimitedInteger();
        sumCursor = x.head;
        int carry = 0;
        while(topCursor != null) {
        	int diff = topCursor.value - (bottomCursor == null ? 0 : bottomCursor.value) - carry;
        	if(diff < 0) {
        		diff += 10;
        		carry = 1;
        	}
        	else
        		carry = 0;
        	Digit temp = new Digit();
        	temp.value = diff;
        	sumCursor.next = temp;
        	sumCursor = sumCursor.next;
        	topCursor = topCursor.next;
        	bottomCursor = bottomCursor == null ? null : bottomCursor.next;
        }
        x.head = x.head.next;
        if(x.head.next != null) {
        	Digit preCursor = x.head;
            Digit cursor = preCursor.next;
            while(cursor.next != null) {
            	preCursor = cursor;
            	cursor = cursor.next;
            }
            if(cursor.value == 0)
            	preCursor.next = null;
        }
        return x;
    }

    public UnlimitedInteger multiply(UnlimitedInteger y) {
    	Digit topCursor = this.head;
        Digit bottomCursor = y.head;
        int carry = 0;
        Digit sumCursor = new Digit();
        UnlimitedInteger current = new UnlimitedInteger("0");
        int front = 0;
        
        while(bottomCursor != null) {
            UnlimitedInteger add = new UnlimitedInteger();
            sumCursor = add.head;
            for(int i = 0; i < front; i++) {
        		Digit temp = new Digit();
        		temp.value = 0;
        		sumCursor.next = temp;
        		sumCursor = sumCursor.next;
        	}
        	while(topCursor != null || carry > 0) {
            	int val = carry + (topCursor == null ? 0 : topCursor.value) * bottomCursor.value;
            	carry = val / 10;
            	val = val % 10;
            	Digit temp = new Digit();
            	temp.value = val;
            	sumCursor.next = temp;
            	sumCursor = sumCursor.next;
            	if (topCursor != null) {
            		topCursor = topCursor.next;
            	}
            }
        	add.head = add.head.next;
        	current = current.add(add);
        	topCursor = this.head;
        	bottomCursor = bottomCursor.next;
        	front++;
        }
        
        
        
        
        return current;
    }
    
    public UnlimitedInteger pow(int y) {
        if(y == 1)
        	return this;
        return this.multiply(this.pow(y-1));
    }
    
    public UnlimitedInteger factorial() {
        if(this.head.value == 1 && this.head.next == null)
        	return this;
        UnlimitedInteger one = new UnlimitedInteger("1");
        return this.multiply(this.subtract(one).factorial());
    }
    public String toString() {
        String s = "";
        Digit cursor = head;
        while (cursor != null) {
        	s = Integer.toString(cursor.value) + s;
        	cursor = cursor.next;
        }
        return s;
    }
}
