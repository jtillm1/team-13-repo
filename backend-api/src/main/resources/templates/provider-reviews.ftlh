<#import "layout.ftlh" as layout>
<@layout.page title="Reviews">

  <section class="page-section tight">
    <div class="container">
      <div class="section-heading">
        <h1>Customer reviews</h1>
        <p>${unansweredCount} review(s) without a reply. Replies are public on your profile.</p>
      </div>

      <#if reviews?size == 0>
        <div class="card">
          <h3>No reviews yet</h3>
          <p>Customers can review an order once it has been delivered.</p>
        </div>
      <#else>
        <#list reviews as r>
          <div class="card" style="margin-bottom:16px;">
            <div class="review-stars"><#list 1..5 as i><#if i lte r.rating>&#9733;<#else>&#9734;</#if></#list></div>
            <p style="margin:4px 0;"><#if (r.comment!'')?has_content>${r.comment}<#else><em>No written comments</em></#if></p>
            <span style="font-size:0.85rem; color:var(--color-text-muted);">${r.customer.firstName} &middot; ${r.order.plan.name}</span>

            <form method="post" action="/providers/${cookId?c}/reviews/${r.id?c}/reply" style="margin-top:12px;">
              <div class="form-group">
                <label for="reply-${r.id?c}"><#if r.reply??>Your reply (edit to replace it)<#else>Reply to this review</#if></label>
                <textarea id="reply-${r.id?c}" name="reply" maxlength="1000" required>${r.reply!''}</textarea>
              </div>
              <button type="submit" class="btn btn-outline btn-small"><#if r.reply??>Update reply<#else>Post reply</#if></button>
            </form>
          </div>
        </#list>
      </#if>
    </div>
  </section>

</@layout.page>
