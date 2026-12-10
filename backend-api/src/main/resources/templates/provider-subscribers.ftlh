<#import "layout.ftlh" as layout>
<@layout.page title="Subscribers">

  <section class="page-section tight">
    <div class="container">
      <div class="section-heading">
        <h1>Subscribers</h1>
        <p>${activeCount} active subscriber(s) across your plans.</p>
      </div>

      <#if subscriptions?size == 0>
        <div class="card">
          <h3>No subscribers yet</h3>
          <p>When a customer subscribes to one of your plans, they will show up here.</p>
          <a href="/providers/${cookId?c}/plans" class="btn btn-outline btn-small">View my plans</a>
        </div>
      <#else>
        <div class="grid grid-2">
          <#list subscriptions as sub>
            <div class="card">
              <h3>${sub.customerName}</h3>
              <p style="color:var(--color-text-muted); margin:0;">${sub.customerEmail}</p>
              <p style="margin:8px 0;"><span class="tag">${sub.status}</span> ${sub.planName}</p>
              <p style="margin:4px 0;">${sub.servings} serving(s) per delivery &middot; delivered on ${sub.deliveryDay}</p>
              <p style="margin:4px 0;">${sub.price} per delivery</p>
              <p style="margin:4px 0; font-size:0.9rem;">Subscribed ${sub.since}<#if !sub.active> &middot; cancelled ${sub.cancelledOn}</#if></p>
              <p style="margin:4px 0; font-size:0.9rem;">Last delivered: ${sub.lastDelivered}</p>
              <#if sub.active>
                <form method="post" action="/providers/${cookId?c}/subscribers/${sub.id?c}/delivered">
                  <button type="submit" class="btn btn-primary btn-small">Mark delivered</button>
                </form>
              </#if>
              <#if sub.notes != "-">
                <p style="color:var(--color-text-muted); font-size:0.9rem;">Notes: ${sub.notes}</p>
              </#if>
            </div>
          </#list>
        </div>
      </#if>
    </div>
  </section>

</@layout.page>
