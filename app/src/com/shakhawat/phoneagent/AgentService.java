package com.shakhawat.phoneagent;
import android.accessibilityservice.AccessibilityService;
import android.accessibilityservice.GestureDescription;
import android.graphics.Path;
import android.view.accessibility.AccessibilityEvent;
import android.view.accessibility.AccessibilityNodeInfo;
import java.util.List;
public class AgentService extends AccessibilityService {
    public static AgentService instance;
    @Override public void onServiceConnected(){ instance=this; }
    @Override public void onAccessibilityEvent(AccessibilityEvent e){}
    @Override public void onInterrupt(){}
    @Override public void onDestroy(){ if(instance==this) instance=null; super.onDestroy(); }
    public boolean scroll(boolean down){
        AccessibilityNodeInfo root=getRootInActiveWindow();
        if(root!=null && scrollNode(root,down)) return true;
        // fallback gesture swipe
        int w=getResources().getDisplayMetrics().widthPixels;
        int h=getResources().getDisplayMetrics().heightPixels;
        Path p=new Path();
        if(down){ p.moveTo(w/2f,h*0.75f); p.lineTo(w/2f,h*0.30f); }
        else { p.moveTo(w/2f,h*0.30f); p.lineTo(w/2f,h*0.75f); }
        GestureDescription g=new GestureDescription.Builder()
            .addStroke(new GestureDescription.StrokeDescription(p,0,350)).build();
        return dispatchGesture(g,null,null);
    }
    private boolean scrollNode(AccessibilityNodeInfo n, boolean down){
        if(n==null) return false;
        if(n.isScrollable()){
            return n.performAction(down?AccessibilityNodeInfo.ACTION_SCROLL_FORWARD:AccessibilityNodeInfo.ACTION_SCROLL_BACKWARD);
        }
        for(int i=0;i<n.getChildCount();i++){ if(scrollNode(n.getChild(i),down)) return true; }
        return false;
    }
    public boolean tapByText(String text){
        AccessibilityNodeInfo root=getRootInActiveWindow();
        if(root==null||text==null||text.trim().isEmpty()) return false;
        List<AccessibilityNodeInfo> nodes=root.findAccessibilityNodeInfosByText(text.trim());
        if(nodes==null) return false;
        for(AccessibilityNodeInfo n: nodes){
            AccessibilityNodeInfo cur=n;
            while(cur!=null){
                if(cur.isClickable() && cur.performAction(AccessibilityNodeInfo.ACTION_CLICK)) return true;
                cur=cur.getParent();
            }
        }
        return false;
    }
    public boolean back(){ return performGlobalAction(GLOBAL_ACTION_BACK); }
    public boolean home(){ return performGlobalAction(GLOBAL_ACTION_HOME); }
}
