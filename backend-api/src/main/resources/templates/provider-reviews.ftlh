<#import "layout.ftlh" as layout>
<@layout.page title="Orders">

  <section class="page-section tight">
    <div class="container">
      <div class="section-heading">
        <h1>One-time orders</h1>
        <p>${activeCount} order(s) waiting for delivery. Press "Mark delivered" once the food has gone out.</p>
      </div>

      <#if orders?size == 0>
        <div class="card">
          <h3>No orders yet</h3>
          <p>When a customer places a one-time order for one of your plans, it will show up here.</p>
          <a href="/providers/${cookId?c}/plans" class="btn btn-outline btn-small">View my plans</a>
        </div>
      <#else>
        <div class="grid grid-2">
          <#list orders as o>
            <div class="card">
              <h3>${o.plan.name}</h3>
              <p style="margin:0;">${o.customer.firstName} ${o.customer.lastName}</p>
              <p style="color:var(--color-text-muted); margin:0;">${o.customer.email}</p>
              <p style="margin:8px 0;"><span class="status-badge status-${o.status.label?lower_case}">${o.status.label}</span></p>
              <p style="margin:4px 0;">Quantity ${o.quantity} &middot; deliver on ${o.deliveryDate!'-'}</p>
              <p style="margin:4px 0;">Total &#36;${(o.total!0)?string("0.00")}</p>
              <#if (o.notes!'')?has_content>
                <p style="color:var(--color-text-muted); font-size:0.9rem;">Notes: ${o.notes}</p>
              </#if>
              <#if o.active>
                <form method="post" action="/providers/${cookId?c}/orders/${o.id?c}/delivered">
                  <button type="submit" class="btn btn-primary btn-small">Mark delivered</button>
                </form>
              <#elseif o.delivered>
                <p style="font-size:0.9rem; color:var(--color-text-muted);"><#if o.reviewed>Customer left a review<#else>Delivered</#if></p>
              </#if>
            </div>
          </#list>
        </div>
      </#if>
    </div>
  </section>

</@layout.page>
