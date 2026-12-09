<#import "layout.ftlh" as layout>
<@layout.page title="Subscription Activity">

  <section class="page-section tight">
    <div class="container">
      <div class="section-heading">
        <h1>Subscription activity</h1>
        <p>Every time a customer subscribes to, changes or cancels one of your plans, it appears here.</p>
      </div>

      <#if events?size == 0>
        <div class="card">
          <h3>Nothing yet</h3>
          <p>You will see a message here as soon as a customer subscribes, edits or cancels.</p>
        </div>
      <#else>
        <#list events as event>
          <div class="card" style="margin-bottom:12px;">
            <p style="margin:0;">
              <strong style="color:${event.color};">${event.type}</strong>
              <#if event.fresh><span class="tag">New</span></#if>
            </p>
            <p style="margin:4px 0;"><strong>${event.customerName}</strong> ${event.phrase} <strong>${event.planName}</strong></p>
            <#if event.details != "-">
              <p style="margin:4px 0; color:var(--color-text-muted);">${event.details}</p>
            </#if>
            <p style="margin:4px 0; font-size:0.85rem; color:var(--color-text-muted);">${event.when}</p>
          </div>
        </#list>
      </#if>
    </div>
  </section>

</@layout.page>
