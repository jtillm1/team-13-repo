<#import "layout.ftlh" as layout>
<@layout.page title=(cook.name!'Cook')>

  <#assign planList = (plans![])>
  <#assign reviewList = (reviews![])>

  <section class="page-section tight">
    <div class="container">
      <a href="/browse-cooks">&larr; Back to Browse Cooks</a>

      <div class="card" style="margin-top:16px; display:flex; gap:20px; flex-wrap:wrap; align-items:flex-start;">
        <div class="cook-photo" style="width:110px; height:110px; flex-shrink:0;">
          <#if cook.imageUrl?has_content>
            <img src="${cook.imageUrl}" alt="${cook.name!''}">
          <#else>
            ${(cook.name!'?')?substring(0, 1)}
          </#if>
        </div>
        <div>
          <h1 style="margin-bottom:6px;">${cook.name!''}</h1>
          <span class="rating"><#if cook.rating??>&#9733; ${cook.rating?string("0.0")}<#else>New</#if></span>
          <div class="tag-row" style="margin-top:10px;">
            <#if cook.cuisine?has_content><span class="tag">${cook.cuisine}</span></#if>
            <#list (cook.dietaryOptions)![] as d><span class="tag">${d}</span></#list>
          </div>
          <p style="margin-top:12px;">${cook.description!''}</p>
        </div>
      </div>
    </div>
  </section>

  <section class="page-section tight">
    <div class="container">
      <div class="section-heading">
        <h2>Meal plans</h2>
        <p>Order a plan once, or subscribe to get it delivered on a schedule.</p>
      </div>

      <#if planList?size == 0>
        <p style="color:var(--color-text-muted);">This cook hasn't listed any meal plans yet.</p>
      <#else>
        <div class="grid grid-3">
          <#list planList as p>
            <div class="card">
              <h3 style="margin-bottom:6px;">${p.name}</h3>
              <p style="color:var(--color-text-muted); margin-bottom:8px;">
                ${p.frequency.label} &middot; ${p.mealsPerDelivery} meals per delivery
              </p>
              <p style="font-size:0.9rem;">${p.description!''}</p>
              <div class="tag-row" style="margin-bottom:10px;">
                <#list (p.dietaryOptions)![] as d><span class="tag">${d}</span></#list>
              </div>
              <p style="font-weight:700; color:var(--color-primary);">$${p.price?string("0.00")} per delivery</p>
              <a href="/browse-cooks/${cook.id?c}?plan=${p.id?c}#order" class="btn btn-primary btn-small">Choose this plan</a>
            </div>
          </#list>
        </div>
      </#if>
    </div>
  </section>

  <section class="page-section tight" id="order">
    <div class="container">
      <div class="section-heading">
        <h2>Order or subscribe</h2>
      </div>

      <div class="card form-card">
        <#if !customerId??>
          <div style="text-align:center;">
            <p>You need an account to place an order.</p>
            <a href="/customers/new" class="btn btn-primary">Sign Up to Order</a>
            <a href="/customers/login" class="btn btn-outline">Log In</a>
          </div>
        <#elseif planList?size == 0>
          <p>There's nothing to order from this cook yet.</p>
        <#else>
          <form method="post" action="/orders" novalidate>
            <input type="hidden" name="cookId" value="${cook.id?c}">

            <div class="form-group">
              <label for="planId">Plan</label>
              <select id="planId" name="planId">
                <#list planList as p>
                  <option value="${p.id?c}" <#if (selectedPlanId!0) == p.id>selected</#if>>${p.name} - $${p.price?string("0.00")}</option>
                </#list>
              </select>
            </div>

            <div class="form-group">
              <label>Order type</label>
              <div class="checkbox-row">
                <label class="checkbox-pill"><input type="radio" name="orderType" value="ONE_TIME" checked> One-time order</label>
                <label class="checkbox-pill"><input type="radio" name="orderType" value="SUBSCRIBE"> Subscribe to this plan</label>
              </div>
            </div>

            <div class="form-group">
              <label for="quantity">Quantity (for a subscription, servings per delivery)</label>
              <input type="number" id="quantity" name="quantity" min="1" max="20" value="1">
            </div>

            <div class="form-group">
              <label for="date">Delivery date (for a subscription, its weekday becomes your delivery day)</label>
              <input type="date" id="date" name="date" min="${today!''}" value="${today!''}">
            </div>

            <div class="form-group">
              <label for="notes">Notes for the cook (optional)</label>
              <textarea id="notes" name="notes" maxlength="500"></textarea>
            </div>

            <#if orderError??><p class="field-error">${orderError}</p></#if>

            <button type="submit" class="btn btn-primary btn-block">Confirm</button>
          </form>
        </#if>
      </div>
    </div>
  </section>

  <section class="page-section tight">
    <div class="container">
      <div class="section-heading">
        <h2>Customer reviews (${reviewList?size})</h2>
      </div>
      <div class="card">
        <#list reviewList as r>
          <div class="review">
            <div class="review-stars"><#list 1..5 as i><#if i lte r.rating>&#9733;<#else>&#9734;</#if></#list></div>
            <p style="margin:4px 0;"><#if r.comment?has_content>${r.comment}<#else><em>No written comments</em></#if></p>
            <span style="font-size:0.85rem; color:var(--color-text-muted);">${r.customer.firstName} &middot; ${r.order.plan.name}</span>
            <#if (r.reply!'')?has_content>
              <div style="margin-top:8px; padding:10px 14px; border-left:3px solid var(--color-primary); background:rgba(0,0,0,0.03);">
                <strong>Reply from ${cook.name!'the cook'}</strong>
                <p style="margin:4px 0 0;">${r.reply}</p>
              </div>
            </#if>
          </div>
        <#else>
          <p>No reviews yet for this cook.</p>
        </#list>
      </div>
    </div>
  </section>

</@layout.page>
