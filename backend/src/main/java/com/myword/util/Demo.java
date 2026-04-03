package com.myword.util;

import java.util.HashSet;

public class Demo {
    public int lengthOfLongestSubstring(String s) {

        int res = 0;
        HashSet set = new HashSet();
        for(int l=0,r=l+1; l<s.length();l++){
            set.add(s.charAt(l));
            while (!set.contains(s.charAt(r)) && r<s.length()){
                set.add(s.charAt(r));
                r++;
            }
            res = Math.max(res,set.size());
            set = new HashSet<>();
        }
        return res;
    }

    public int[] twoSum(int[] nums, int target) {

        int l=0;
        int r;
        for(;l<nums.length;l++){
            r=l+1;
            while (r<nums.length){
                if(nums[l]+nums[r]==target){
                    return new int[]{l,r};
                }
                r++;
            }
        }
        return null;
    }

    public void moveZeroes(int[] nums) {
        if(nums==null){
            return;
        }
        int l=0,r;
            for(r=l;r<nums.length;r++){
                if(nums[r]!=0){
                    nums[l]=nums[r];
                    l++;
                }
            }
            for(;l<nums.length;l++){
                nums[l]=0;
            }
    }

    public class ListNode {
        int val;
        ListNode next;
        ListNode() {}
        ListNode(int val) { this.val = val; }
        ListNode(int val, ListNode next) { this.val = val; this.next = next; }
    }
    public ListNode reverseList(ListNode head) {
        ListNode cur = head;
        ListNode last = null;
        while (cur!=null){
            ListNode next = cur.next;
            cur.next=last;
            last = cur;
            cur = next;
        }
        return last;
    }

    public String longestCommonPrefix(String[] strs) {
        if(strs==null || strs.length==0){
            return null;
        }

        String first = strs[0];

        for(int i = 0;i<first.length();i++){
            for(int j=1;j<strs.length;j++){
                if(i == strs[j].length() || strs[j].charAt(i)!=first.charAt(i)){
                    return first.substring(0,i);
                }
            }
        }
        return first;
    }
}
