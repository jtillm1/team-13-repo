<#import "layout.ftlh" as layout>
<@layout.page title="Dashboard">

  <section class="page-section tight">
    <div class="container">
      <div class="section-heading">
        <h1>My Dashboard</h1>
        <p>Your profile, meal plan subscriptions, and orders.</p>
      </div>

      <div class="card">
        <div style="display:flex; justify-content:space-between; align-items:flex-start; flex-wrap:wrap; gap:12px;">
          <div>
            <h3>${customer.firstName} ${customer.lastName}</h3>
            <p style="color:var(--color-text-muted);">${customer.email}</p>
          </div>
          <a href="/customers/${customer.id?c}/edit" class="btn btn-outline btn-small">Settings</a>
        </div>

        <p style="margin-bottom:6px;"><strong>Dietary preferences</strong></p>
        <div class="tag-row" style="margin-bottom:16px;">
          <#list customer.dietaryPreferences as d>
            <span class="tag">${d}</span>
          <#else>
            <span style="color:var(--color-text-muted);">None selected</span>
          </#list>
        </div>

        <p style="margin-bottom:6px;"><strong>Cuisine preferences</strong></p>
        <div class="tag-row">
          <#list customer.cuisinePreferences as c>
            <span class="tag">${c}</span>
          <#else>
            <span style="color:var(--color-text-muted);">None selected</span>
          </#list>
        </div>
      </div>
    </div>
  </section>

  <section class="page-section tight">
    <div class="container">
      <div class="section-heading">
        <h2>Meal plan subscriptions</h2>
      </div>
      <div class="card">
        <#list (subscriptions![]) as s>
          <div class="order-item">
            <div>
              <strong>${s.planName!''}</strong> - ${s.plan.cookName!''}<br>
              <span style="color:var(--color-text-muted); font-size:0.9rem;">
                ${s.servings} serving(s) &middot; every ${s.deliveryDay!'-'} &middot; $${(s.priceAtSignup!0)?string("0.00")} per delivery<#if s.lastDeliveredDate??> &middot; last delivered ${s.lastDeliveredDate}</#if>
              </span>
            </div>
            <div style="display:flex; align-items:center; gap:8px; flex-wrap:wrap;">
              <span class="status-badge status-${s.status.label?lower_case}">${s.status.label}</span>
              <#if s.status.label == "Active">
                <a href="/subscriptions/${s.id?c}/edit" class="btn btn-outline btn-small">Edit</a>
                <form method="post" action="/subscriptions/${s.id?c}/cancel"
                      onsubmit="return confirm('Cancel this subscription?');">
                  <button type="submit" class="btn btn-danger btn-small">Cancel</button>
                </form>
              </#if>
            </div>
          </div>
        <#else>
          <p>No subscriptions yet. <a href="/browse-cooks">Browse cooks</a> to find a plan.</p>
        </#list>
      </div>
    </div>
  </section>

  <section class="page-section tight">
    <div class="container">
      <div class="section-heading">
        <h2>Order history</h2>
      </div>
      <div class="card">
        <#list (orders![]) as o>
          <div class="order-item">
            <div>
              <strong>${o.plan.name}</strong> - ${o.plan.cookName!''}<br>
              <span style="color:var(--color-text-muted); font-size:0.9rem;">
                Qty ${o.quantity} &middot; ${o.deliveryDate!''} &middot; $${(o.total!0)?string("0.00")}
              </span>
            </div>
            <div style="display:flex; align-items:center; gap:8px; flex-wrap:wrap;">
              <span class="status-badge status-${o.status.label?lower_case}">${o.status.label}</span>
              <#if o.active>
                <form method="post" action="/orders/${o.id?c}/received">
                  <button type="submit" class="btn btn-primary btn-small">Mark as received</button>
                </form>
                <form method="post" action="/orders/${o.id?c}/cancel"
                      onsubmit="return confirm('Cancel this order?');">
                  <button type="submit" class="btn btn-outline btn-small">Cancel</button>
                </form>
              <#elseif o.delivered>
                <#if o.reviewed>
                  <span style="color:var(--color-text-muted); font-size:0.85rem;">Review submitted</span>
                <#else>
                  <a href="/orders/${o.id?c}/review" class="btn btn-accent btn-small">Leave a Review</a>
                </#if>
              </#if>
            </div>
          </div>
        <#else>
          <p>You haven't placed any orders yet. <a href="/browse-cooks">Browse cooks</a> to get started.</p>
        </#list>
      </div>
    </div>
  </section>

</@layout.page>