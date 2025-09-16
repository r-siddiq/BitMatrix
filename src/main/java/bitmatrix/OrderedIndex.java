package bitmatrix;

import java.util.ArrayList;

public class OrderedIndex implements Index {
	
	private String name;
	
	/*
	 * Each index value is represented by an IndexEntry
	 * containing the key value and the list of row numbers.
	 */
	private class IndexEntry {
		int key;
		ArrayList<Integer> rows = new ArrayList<>();
	}
	
	private ArrayList<IndexEntry> entries = new ArrayList<>();
	
	public OrderedIndex() {
		name="";
	}
	
	public OrderedIndex(String indexName) {
		this.name = indexName;
	}

	// add a new IndexEntry or
	// add the row_no to an existing entry
	@Override
	public boolean insert(int key, int row_no) {
		int idx = searchGE(key);
		if (idx < entries.size() && entries.get(idx).key == key) {
			entries.get(idx).rows.add(row_no);
		} else {
			IndexEntry newEntry = new IndexEntry();
			newEntry.key = key;
			newEntry.rows.add(row_no);
			entries.add(idx, newEntry);
		}
		return true;
	}

	// return the row number of the key.
	// -1 if the key does not exist
	// if there are multiple row numbers, return the first one.
	@Override
	public int lookupOne(int key) {
		int idx = searchEQ(key);
		if (idx == -1) {
			return -1;
		}
		return entries.get(idx).rows.get(0);
	}

	// return the list of row number for the key.
	// if the key does not exist, return an empty list.
	@Override
	public ArrayList<Integer> lookupMany(int key) {
		int idx = searchEQ(key);
		if (idx == -1) {
			return new ArrayList<>();
		}
		return new ArrayList<>(entries.get(idx).rows);
	}

	// delete row_number from the list of row numbers for the key
	// if the key is not found, return false
	// if the list of row_number is empty, delete the index entry
	@Override
	public boolean delete(int key, int row_no) {
		int idx = searchEQ(key);
		if (idx == -1) {
			return false;
		}
		IndexEntry entry = entries.get(idx);
		if (!entry.rows.remove((Integer) row_no)) {
			return false;
		}
		if (entry.rows.isEmpty()) {
			entries.remove(idx);
		}
		return true;
	}
	
	/*
	 * return -1 if the key not found in entries
	 * return index of entries equal to key
	 */

	// perform binary search for key value
	private int searchEQ(int key) {
		int low = 0;
		int high = entries.size() - 1;
		while (low <= high) {
			int mid = (low + high) / 2;
			int midVal = entries.get(mid).key;
			if (midVal < key) {
				low = mid + 1;
			} else if (midVal > key) {
				high = mid - 1;
			} else {
				return mid; // key found
			}
		}
		return -1; // key not found
	}
	
	/*
	 * return index of entry equal to key 
	 * or where to add the new entry
	 */

	// perform binary search
	private int searchGE(int key) {
		int low = 0;
		int high = entries.size() - 1;
		while (low <= high) {
			int mid = (low + high) / 2;
			int midVal = entries.get(mid).key;
			if (midVal < key) {
				low = mid + 1;
			} else if (midVal > key) {
				high = mid - 1;
			} else {
				return mid; // key found
			}
		}
		return low; // key not found, return insertion point
	}

	public void diagnosticPrint() {
		System.out.println(name);
		for (IndexEntry entry : entries) {
			System.out.printf("%d, %s\n", entry.key, entry.rows.toString());
		}
	}
}
