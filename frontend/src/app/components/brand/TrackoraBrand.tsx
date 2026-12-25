import Image from "next/image";
import styles from "./TrackoraBrand.module.css";

interface TrackoraBrandProps {
  showTagline?: boolean;
  size?: number;
}

export function TrackoraBrand({
  showTagline = true,
  size = 42,
}: TrackoraBrandProps) {
  return (
    <span className={styles.wrap}>
      <Image
        src="/images/trackora-mark.png"
        alt=""
        width={size}
        height={size}
        priority
        className={styles.mark}
        aria-hidden="true"
      />
      <span className={styles.copy}>
        <span className={styles.wordmark}>
          <span>TR</span>
          <svg
            viewBox="0 0 24 22"
            width="19"
            height="17"
            className={styles.letterA}
            aria-hidden="true"
          >
            <path d="M12 1L23 21H17.6L12 10.2L6.4 21H1L12 1Z" fill="#FFFFFF" />
            <polygon points="12,12.5 15.6,21 8.4,21" fill="#F58220" />
          </svg>
          <span>CKORA</span>
        </span>
        {showTagline && (
          <span className={styles.taglineRow}>
            <span className={styles.taglineRule} aria-hidden="true" />
            <span className={styles.tagline}>Track Smarter. Protect Better.</span>
            <span className={styles.taglineRule} aria-hidden="true" />
          </span>
        )}
      </span>
    </span>
  );
}
