# Virtual Try-On Data Model

## Goal

This product takes one or more user images plus one or more clothing article images and produces AI-generated virtual try-on results. The data model should support:

- user identity and account state
- source image management
- clothing article inputs
- prompt management for image-generation models
- subscription tiers and entitlement rules
- usage tracking and quota enforcement
- generation requests and generated outputs

## Core Objects

### User

Represents the account that owns uploads, subscriptions, and generated try-on activity.

Core fields:

- `id`
- `email`
- `display_name`
- `status`

Relationships:

- one user has many subjects
- one user has many images
- one user has many subscriptions
- one user has many generation requests
- one user has many generated images
- one user has many usage events

### Subject

Represents the person identity used in virtual try-on. In the initial product this will usually map to the user themselves, but keeping it separate from `User` gives you a clean place to manage reference-photo sets.

Core fields:

- `id`
- `user_id`
- `label`
- `status`
- `notes` nullable

Relationships:

- one subject belongs to one user
- one subject has many subject images
- one subject can be used in many generation requests

### SubjectImage

Join object between subjects and images. This represents the set of user-uploaded images of themselves that can be used as reference material.

Core fields:

- `id`
- `subject_id`
- `image_id`
- `role`
- `sort_order`
- `is_primary`

Suggested `role` values:

- `face_reference`
- `full_body_reference`
- `side_angle_reference`
- `detail_reference`

### Image

Represents any stored image asset in the system. This should be a shared asset model rather than separate tables for each image use case.

Core fields:

- `id`
- `owner_user_id` nullable
- `storage_key` or `url`
- `image_type`
- `mime_type`
- `width`
- `height`
- `source`
- `visibility`
- `metadata`

Suggested `image_type` values:

- `subject_reference`
- `garment_reference`
- `generated_output`
- `mask`
- `derived`

Relationships:

- an image may belong to a user
- a subject can reference many images through `SubjectImage`
- a garment can reference many images through `GarmentImage`
- a generation request can reference many input images through `GenerationRequestImage`
- a generated image points to one stored image

### Garment

Represents a clothing article that can be used in try-on generation. This may come from a merchant catalog, an internal catalog, or direct user upload.

Core fields:

- `id`
- `owner_user_id` nullable
- `title`
- `category`
- `brand`
- `description`
- `source_type`
- `external_reference` nullable
- `status`

Relationships:

- one garment has many garment images
- one garment can be used in many generation requests
- a garment may be user-owned or catalog-owned

### GarmentImage

Join object between garments and images, since a garment may have front, back, detail, flat lay, or model shots.

Core fields:

- `id`
- `garment_id`
- `image_id`
- `view_type`
- `sort_order`
- `is_primary`

### PromptTemplate

Represents a reusable prompt definition used to instruct the image-generation model. This should be versioned because prompt tuning will change over time and old generations should remain reproducible.

Core fields:

- `id`
- `name`
- `purpose`
- `model_provider`
- `model_name`
- `template_text`
- `version`
- `is_active`
- `input_schema`

Relationships:

- one prompt template can be used by many generation requests
- one prompt template can be tied to a specific generation mode or experiment

### GenerationRequest

Represents a single virtual try-on request submitted by a user. This is the central workflow object.

Core fields:

- `id`
- `user_id`
- `subject_id`
- `subscription_id` nullable
- `prompt_template_id`
- `status`
- `requested_output_count`
- `generation_mode`
- `provider`
- `model_name`
- `failure_reason` nullable

Relationships:

- one generation request belongs to one user
- one generation request targets one subject
- one generation request uses one prompt template
- one generation request can have many request input images
- one generation request can have many garment inputs
- one generation request can produce many generated images
- one generation request should be linked to the usage event that consumed quota

### GenerationRequestImage

Join object linking a generation request to the exact input images used during that run. This is distinct from `SubjectImage` and `GarmentImage`, which represent the long-lived image libraries.

Core fields:

- `id`
- `generation_request_id`
- `image_id`
- `role`
- `sort_order`

Suggested `role` values:

- `subject_reference`
- `garment_reference`
- `mask`
- `pose_reference`

### GenerationRequestGarment

Join object linking a generation request to garments.

Core fields:

- `id`
- `generation_request_id`
- `garment_id`
- `role`
- `sort_order`

### GeneratedImage

Represents an output produced by a generation request. A single request may yield multiple candidate images.

Core fields:

- `id`
- `user_id`
- `generation_request_id`
- `image_id`
- `variant_index`
- `status`
- `provider_job_id` nullable
- `prompt_snapshot`
- `seed` nullable
- `quality_score` nullable
- `selected_by_user`

Relationships:

- many generated images belong to one generation request
- one generated image belongs to one user
- each generated image references one output `Image`

### SubscriptionPlan

Represents a tier definition such as Free, Basic, Pro, or Enterprise.

Core fields:

- `id`
- `name`
- `billing_interval`
- `price`
- `status`
- `monthly_generation_quota`
- `concurrent_generation_limit`
- `max_input_images_per_request`
- `max_output_images_per_request`
- `allowed_generation_modes`

Relationships:

- one plan can be used by many subscriptions

### Subscription

Represents a user's enrollment in a plan. This should track billing-provider state but not replace the external billing system.

Core fields:

- `id`
- `user_id`
- `subscription_plan_id`
- `billing_provider`
- `external_subscription_id`
- `status`
- `current_period_start`
- `current_period_end`
- `cancel_at_period_end`

Relationships:

- one user has many subscriptions over time
- one subscription belongs to one plan
- one subscription can be referenced by many generation requests and usage events

### UsageEvent

Represents quota consumption or quota grants. A ledger model is better than only storing a current counter because it supports auditability and future billing changes.

Core fields:

- `id`
- `user_id`
- `subscription_id` nullable
- `event_type`
- `units`
- `balance_bucket`
- `reference_type`
- `reference_id`
- `notes` nullable

Suggested `event_type` values:

- `grant`
- `consume`
- `refund`
- `adjustment`
- `expiration`

Relationships:

- one user has many usage events
- a usage event may point to a subscription
- a usage event may point to a generation request

## Recommended Relationship Shape

At a high level:

- `User` 1:N `Subject`
- `User` 1:N `Image`
- `User` 1:N `Subscription`
- `SubscriptionPlan` 1:N `Subscription`
- `User` 1:N `GenerationRequest`
- `User` 1:N `GeneratedImage`
- `Subject` N:M `Image` through `SubjectImage`
- `Subject` 1:N `GenerationRequest`
- `PromptTemplate` 1:N `GenerationRequest`
- `GenerationRequest` N:M `Image` through `GenerationRequestImage`
- `GenerationRequest` N:M `Garment` through `GenerationRequestGarment`
- `Garment` N:M `Image` through `GarmentImage`
- `GenerationRequest` 1:N `GeneratedImage`
- `GeneratedImage` 1:1 `Image` in the common case
- `User` 1:N `UsageEvent`
- `Subscription` 1:N `UsageEvent`

## Product-Level Notes

### 1. Keep images generic

Do not create separate storage concepts for subject photos, garment photos, and generated outputs. Use one `Image` model for the stored asset, and classify business meaning through relationships like `SubjectImage`, `GarmentImage`, and `GeneratedImage`.

### 2. Separate subject identity from the account

The person being dressed is not exactly the same concept as the account holder. A separate `Subject` object gives you a clean home for curated self-images and leaves room for future cases like managed clients, shared closets, or multiple reference sets.

### 3. Keep prompts versioned

Prompt changes affect output quality and reproducibility. Store a reusable prompt template, but also snapshot the final rendered prompt on each generated image or request.

### 4. Treat quota as a ledger

A ledger-based `UsageEvent` model is more flexible than a single `remaining_credits` field. It supports monthly grants, refunds for failed jobs, manual admin adjustments, and future pricing changes.

### 5. Separate garments from images

The clothing article is the business object. Images are evidence or representations of that object. That separation will matter once you support multiple images per garment, product metadata, or merchant integrations.

### 6. Make generation requests first-class

The virtual try-on workflow needs a durable object for status, retries, provider job IDs, billing linkage, failure tracking, and output grouping. That should be `GenerationRequest`.

## Minimal First Pass

If you want the smallest useful initial implementation, start with:

- `User`
- `Subject`
- `SubjectImage`
- `Image`
- `Garment`
- `GarmentImage`
- `PromptTemplate`
- `GenerationRequest`
- `GenerationRequestImage`
- `GeneratedImage`
- `SubscriptionPlan`
- `Subscription`
- `UsageEvent`

That is enough to support the main product loop without over-modeling early.
