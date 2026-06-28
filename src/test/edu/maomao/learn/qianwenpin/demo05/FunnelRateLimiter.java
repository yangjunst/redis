package edu.maomao.learn.qianwenpin.demo05;

import java.util.HashMap;
import java.util.Map;

/* TODO
    该代码示例源于书籍示例。语法，没有任何问题。为啥抄了一边，也不知道本实例具体解决了
    什么问题。诚如自己多月之前的总结。语法，语义，语境，思想都很重要，单纯的掌握某一项
    或某几项，难以完全捕捉程序的全部惊魂血液，一起掌握*/
/**
 * @description:
 * @auther: 雪域青竹
 * @version: 1.0
 * @create 2026/6/28 13:44
 */
public class FunnelRateLimiter {
  static class Funnel {
      int capacity;
      float leakingRate;
      int leftQuota;
      long leakingTs;

      public Funnel(int capacity, float leakingRate) {
          this.capacity = capacity;
          this.leakingRate = leakingRate;
          this.leftQuota=capacity;
          this.leakingTs = System.currentTimeMillis();
      }

      void makeSpace(){
          long nowTs=System.currentTimeMillis();
          long deltaTs=nowTs-leakingTs;
          int deltaQuota=(int) (deltaTs*leakingRate);
          if(deltaQuota<0){
              this.leftQuota=capacity;
              this.leakingTs=nowTs;
              return;
          }

          if (deltaQuota<1){
              return;
          }

          this.leftQuota+=deltaQuota;
          this.leakingTs=nowTs;
          if(this.leftQuota>capacity){
              this.leftQuota=capacity;
          }
      }

      boolean watering(int quota){
          makeSpace();
          if(this.leftQuota>=quota){
              this.leftQuota-=quota;
              return true;
          }
          return false;
      }
  }
    private Map<String,Funnel> funnels=new HashMap<>();

  public boolean isActionAllowed(String userId,String actionKey,int capacity,float leakingRate){
      String key=String.format("%s:%s",userId,actionKey);
      Funnel funnel = funnels.get(key);
      if(funnel==null){
          funnel=new Funnel(capacity,leakingRate);
          funnels.put(key,funnel);
      }
      return funnel.watering(1);
  }

}
